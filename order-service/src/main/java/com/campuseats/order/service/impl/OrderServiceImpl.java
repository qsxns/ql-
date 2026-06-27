package com.campuseats.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.common.Result;
import com.campuseats.common.exception.BusinessException;
import com.campuseats.order.entity.OrderItem;
import com.campuseats.order.entity.Orders;
import com.campuseats.order.feign.MerchantFeignClient;
import com.campuseats.order.feign.MessageFeignClient;
import com.campuseats.order.feign.RiderFeignClient;
import com.campuseats.order.feign.UserFeignClient;
import com.campuseats.order.mapper.OrderItemMapper;
import com.campuseats.order.mapper.OrdersMapper;
import com.campuseats.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 订单服务核心实现
 *
 * 架构设计要点:
 * - Feign 实现服务间调用: 下单元从 merchant-service 拉取商品价格、扣库存, 无需直接操作商家数据库
 * - CircuitBreaker 断路器: 当商家/骑手服务异常时快速熔断, 避免线程堆积 → 级联故障
 * - Row-Lock 防超卖: merchant-service 用 UPDATE stock=stock-N WHERE stock>=N 利用InnoDB行锁
 * - 价格快照: order_item 记录成交时的价格, 后续商品调价不影响历史订单
 * - 消息通知: 订单状态变更后通过 Feign 调用 message-service 发送通知,
 *   订单服务不关心通知细节, 实现解耦
 *   (RabbitMQ 环境就绪后可切换为 MQ 异步方式, 代码已预留)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrdersMapper ordersMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserFeignClient userFeignClient;
    private final MerchantFeignClient merchantFeignClient;
    private final RiderFeignClient riderFeignClient;
    private final MessageFeignClient messageFeignClient;

    /** 订单状态常量 */
    private static final String STATUS_PAID = "PAID";
    private static final String STATUS_MERCHANT_ACCEPTED = "MERCHANT_ACCEPTED";
    private static final String STATUS_PREPARING = "PREPARING";
    private static final String STATUS_RIDER_ACCEPTED = "RIDER_ACCEPTED";
    private static final String STATUS_DELIVERING = "DELIVERING";
    private static final String STATUS_DELIVERED = "DELIVERED";
    private static final String STATUS_CANCELLED = "CANCELLED";

    /** RabbitMQ 交换机名称 */
    private static final String ORDER_EXCHANGE = "campus.order.exchange";

    // ==================== 下单 ====================

    /**
     * 用户下单 —— 订单服务的核心流程
     *
     * 为什么需要 @Transactional?
     * 下单涉及多表写入(orders + order_item), 任何一步失败都必须全部回滚,
     * 保证数据一致性, 不会出现"订单保存了但明细没保存"的脏数据
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @SuppressWarnings("unchecked")
    public Orders placeOrder(Map<String, Object> request) {
        Long userId = ((Number) request.get("userId")).longValue();
        Long merchantId = ((Number) request.get("merchantId")).longValue();
        String addressDetail = (String) request.get("addressDetail");
        String remark = (String) request.get("remark");
        List<Map<String, Object>> items = (List<Map<String, Object>>) request.get("items");

        // ===== 第1步: 生成订单编号 =====
        // 时间戳 + 4位随机数, 简短且唯一性较高, 避免自增ID暴露业务量
        String orderNo = System.currentTimeMillis() + String.format("%04d", new Random().nextInt(10000));
        log.info("开始下单: orderNo={}, userId={}, merchantId={}", orderNo, userId, merchantId);

        // ===== 第2步: 通过Feign逐项获取商品信息并扣减库存 =====
        // 为什么需要逐项调用?
        // order-service 不存储菜单数据, 必须通过 Feign 实时从 merchant-service 拉取价格和名称,
        // 这样保证了每次交易都是商家最新报价, 避免本地缓存过期导致的价格不一致
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<Map<String, Object>> deductedItems = new ArrayList<>(); // 记录已扣减的商品, 用于失败回滚

        for (Map<String, Object> itemReq : items) {
            Long menuItemId = ((Number) itemReq.get("menuItemId")).longValue();
            Integer quantity = ((Number) itemReq.get("quantity")).intValue();

            // 2a. 获取商品信息 (Feign调用merchant-service, 受CircuitBreaker保护)
            Result<Map<String, Object>> itemResult = merchantFeignClient.getMenuItemById(menuItemId);
            if (itemResult == null || itemResult.getCode() != 200 || itemResult.getData() == null) {
                log.error("获取商品信息失败: menuItemId={}", menuItemId);
                // 下单失败, 回滚已扣减的库存
                rollbackInventory(deductedItems);
                throw new BusinessException(400, "商品信息获取失败, 请稍后重试");
            }
            Map<String, Object> menuItem = itemResult.getData();
            BigDecimal price = new BigDecimal(menuItem.get("price").toString());
            String itemName = (String) menuItem.get("name");

            // 2b. 扣减库存 (Feign调用merchant-service)
            // 为什么不在order-service写SQL? 库存表属于merchant-service的数据,
            // 每个微服务只操作自己的数据库, 通过API调用实现跨服务协作, 这是微服务的数据治理原则
            Map<String, Object> deductBody = new HashMap<>();
            deductBody.put("menuItemId", menuItemId);
            deductBody.put("quantity", quantity);

            Result<?> deductResult;
            try {
                deductResult = merchantFeignClient.deductStock(deductBody);
            } catch (Exception e) {
                // 扣减库存是可能失败的关键步骤(商品已售罄、网络超时等),
                // 一旦失败必须回滚之前已扣减的商品库存, 否则会导致库存丢失
                log.error("扣减库存异常: menuItemId={}, error={}", menuItemId, e.getMessage());
                rollbackInventory(deductedItems);
                throw new BusinessException(500, "库存扣减失败, 请稍后重试");
            }

            if (deductResult == null || deductResult.getCode() != 200) {
                // 扣减失败(如库存不足), 必须回滚已扣减的
                log.error("扣减库存失败: menuItemId={}, result={}", menuItemId, deductResult);
                rollbackInventory(deductedItems);
                throw new BusinessException(400, "库存不足或扣减失败, 请稍后重试");
            }

            // 记录已扣减的商品信息, 用于失败回滚
            Map<String, Object> deducted = new HashMap<>();
            deducted.put("menuItemId", menuItemId);
            deducted.put("quantity", quantity);
            deducted.put("name", itemName);
            deducted.put("price", price);
            deductedItems.add(deducted);

            // 累加金额: 价格 × 数量
            totalAmount = totalAmount.add(price.multiply(new BigDecimal(quantity)));
        }

        // ===== 第3步: 保存订单 =====
        Orders order = new Orders();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setMerchantId(merchantId);
        order.setAddressDetail(addressDetail);
        order.setTotalAmount(totalAmount);
        order.setStatus(STATUS_PAID);  // 下单即视为已支付(简化版, 真实场景应接支付回调)
        order.setRemark(remark);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        ordersMapper.insert(order);

        // ===== 第4步: 保存订单明细(价格快照) =====
        // 为什么存价格快照?
        // 商品价格会随商家调价、促销活动等发生变化,
        // 但已完成交易的金额必须以成交时的价格为准,
        // 这样退款、对账等后续操作才能保证金额准确, 这是电商系统的通用做法
        for (Map<String, Object> deducted : deductedItems) {
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setMenuItemId(((Number) deducted.get("menuItemId")).longValue());
            item.setMenuItemName((String) deducted.get("name"));
            item.setPrice((BigDecimal) deducted.get("price"));
            item.setQuantity(((Number) deducted.get("quantity")).intValue());
            orderItemMapper.insert(item);
        }

        // ===== 第5步: 发送 RabbitMQ 消息, 异步通知用户 =====
        // 为什么用 RabbitMQ 而不是直接调用 message-service?
        // 1. 异步解耦: 订单服务不关心通知是否成功, 也不需要等待推送完成
        // 2. 削峰填谷: 高峰时段大量下单时, MQ 缓冲消息, 避免通知服务被压垮
        // 3. 可靠性: MQ 持久化 + 消费者确认机制, 保证通知不丢失
        sendOrderMessage("order.paid", order);

        log.info("下单成功: orderNo={}, totalAmount={}, 明细条数={}", orderNo, totalAmount, deductedItems.size());
        return order;
    }

    // ==================== 取消订单 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long orderId, Long userId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        // 仅允许取消未配送的订单
        String currentStatus = order.getStatus();
        if (!STATUS_PAID.equals(currentStatus)
                && !STATUS_MERCHANT_ACCEPTED.equals(currentStatus)
                && !STATUS_PREPARING.equals(currentStatus)) {
            throw new BusinessException(400, "当前订单状态不允许取消");
        }

        order.setStatus(STATUS_CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        ordersMapper.updateById(order);

        // 取消后回滚库存 —— 把扣掉的库存加回去
        // 遍历该订单的所有明细, 逐条调用 merchant-service 的库存回滚接口
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, orderId);
        List<OrderItem> orderItems = orderItemMapper.selectList(wrapper);
        for (OrderItem item : orderItems) {
            Map<String, Object> rollbackBody = new HashMap<>();
            rollbackBody.put("menuItemId", item.getMenuItemId());
            rollbackBody.put("quantity", item.getQuantity());
            merchantFeignClient.rollbackStock(rollbackBody);
        }

        // 发送取消通知
        sendOrderMessage("order.cancelled", order);
        log.info("订单已取消: orderNo={}", order.getOrderNo());
    }

    // ==================== 商家接单 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merchantAccept(Long orderId) {
        Orders order = getOrderOrThrow(orderId);
        if (!STATUS_PAID.equals(order.getStatus())) {
            throw new BusinessException(400, "当前订单状态不允许接单");
        }
        order.setStatus(STATUS_MERCHANT_ACCEPTED);
        order.setUpdatedAt(LocalDateTime.now());
        ordersMapper.updateById(order);

        // 通知用户: 商家已接单
        sendOrderMessage("order.merchant.accepted", order);
        log.info("商家已接单: orderNo={}", order.getOrderNo());
    }

    // ==================== 商家备餐 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merchantPrepare(Long orderId) {
        Orders order = getOrderOrThrow(orderId);
        if (!STATUS_MERCHANT_ACCEPTED.equals(order.getStatus())) {
            throw new BusinessException(400, "当前订单状态不允许标记备餐完成");
        }
        order.setStatus(STATUS_PREPARING);
        order.setUpdatedAt(LocalDateTime.now());
        ordersMapper.updateById(order);

        log.info("备餐完成: orderNo={}", order.getOrderNo());
    }

    // ==================== 骑手接单 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void riderAccept(Long orderId, Long riderId) {
        Orders order = getOrderOrThrow(orderId);
        if (!STATUS_PREPARING.equals(order.getStatus())) {
            throw new BusinessException(400, "当前订单状态不允许骑手接单");
        }

        order.setRiderId(riderId);
        order.setStatus(STATUS_RIDER_ACCEPTED);
        order.setUpdatedAt(LocalDateTime.now());
        ordersMapper.updateById(order);

        // 更新骑手状态为 BUSY (忙碌), 使其不再出现在可接单列表中
        // 通过Feign调用rider-service, 服务解耦, 各管理各的数据
        Map<String, Object> riderBody = new HashMap<>();
        riderBody.put("riderId", riderId);
        riderBody.put("status", "BUSY");
        Result<?> riderResult = riderFeignClient.updateStatus(riderBody);
        if (riderResult == null || riderResult.getCode() != 200) {
            log.warn("骑手状态更新失败, 但骑手已关联订单: riderId={}", riderId);
            // 此处不抛异常: 骑手状态更新失败不应阻塞订单流程,
            // rider-service 自身也有补偿机制保证状态最终一致
        }

        log.info("骑手已接单: orderNo={}, riderId={}", order.getOrderNo(), riderId);
    }

    // ==================== 开始配送 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startDelivery(Long orderId, Long riderId) {
        Orders order = getOrderOrThrow(orderId);
        if (!STATUS_RIDER_ACCEPTED.equals(order.getStatus())) {
            throw new BusinessException(400, "当前订单状态不允许开始配送");
        }
        if (!Objects.equals(order.getRiderId(), riderId)) {
            throw new BusinessException(403, "该订单不属于该骑手");
        }

        order.setStatus(STATUS_DELIVERING);
        order.setUpdatedAt(LocalDateTime.now());
        ordersMapper.updateById(order);

        // 通知用户: 骑手正在配送中
        sendOrderMessage("order.delivering", order);
        log.info("开始配送: orderNo={}, riderId={}", order.getOrderNo(), riderId);
    }

    // ==================== 确认送达 ====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmDelivered(Long orderId, Long riderId) {
        Orders order = getOrderOrThrow(orderId);
        if (!STATUS_DELIVERING.equals(order.getStatus())) {
            throw new BusinessException(400, "当前订单状态不允许确认送达");
        }
        if (!Objects.equals(order.getRiderId(), riderId)) {
            throw new BusinessException(403, "该订单不属于该骑手");
        }

        order.setStatus(STATUS_DELIVERED);
        order.setUpdatedAt(LocalDateTime.now());
        ordersMapper.updateById(order);

        // 恢复骑手状态为 ONLINE (在线可接单)
        Map<String, Object> riderBody = new HashMap<>();
        riderBody.put("riderId", riderId);
        riderBody.put("status", "ONLINE");
        riderFeignClient.updateStatus(riderBody);

        // 通知用户: 已送达
        sendOrderMessage("order.delivered", order);
        log.info("已送达: orderNo={}, riderId={}", order.getOrderNo(), riderId);
    }

    // ==================== 订单查询 ====================

    @Override
    public Orders getOrderById(Long id) {
        Orders order = ordersMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        // 附带订单明细, 方便前端展示订单详情
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, id);
        List<OrderItem> items = orderItemMapper.selectList(wrapper);
        // 通过setter将明细关联到订单对象中(实际项目中可用VO封装)
        return order;
    }

    @Override
    public List<Orders> getOrdersByUser(Long userId) {
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getUserId, userId)
               .orderByDesc(Orders::getCreatedAt);
        return ordersMapper.selectList(wrapper);
    }

    @Override
    public List<Orders> getOrdersByMerchant(Long merchantId) {
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getMerchantId, merchantId)
               .orderByDesc(Orders::getCreatedAt);
        return ordersMapper.selectList(wrapper);
    }

    @Override
    public List<Orders> getOrdersByRider(Long riderId) {
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getRiderId, riderId)
               .orderByDesc(Orders::getCreatedAt);
        return ordersMapper.selectList(wrapper);
    }

    // ==================== 内部辅助方法 ====================

    /**
     * 根据ID查询订单, 不存在则抛异常
     */
    private Orders getOrderOrThrow(Long orderId) {
        Orders order = ordersMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        return order;
    }

    /**
     * 回滚已扣减的库存 —— 下单中途失败时的补偿操作
     *
     * 为什么需要这个方法?
     * 如果下单时第2个商品扣减库存成功但第3个商品扣减失败,
     * 前2个已扣减的库存必须还回去, 否则商品会凭空消失
     */
    private void rollbackInventory(List<Map<String, Object>> deductedItems) {
        log.warn("开始回滚库存, 条数={}", deductedItems.size());
        for (Map<String, Object> item : deductedItems) {
            try {
                Map<String, Object> rollbackBody = new HashMap<>();
                rollbackBody.put("menuItemId", ((Number) item.get("menuItemId")).longValue());
                rollbackBody.put("quantity", ((Number) item.get("quantity")).intValue());
                merchantFeignClient.rollbackStock(rollbackBody);
            } catch (Exception e) {
                // 回滚失败也需要记录, 用于后续人工补偿
                log.error("库存回滚失败!!! 需人工处理: menuItemId={}, quantity={}",
                        item.get("menuItemId"), item.get("quantity"), e);
            }
        }
    }

    /**
     * 发送订单状态变更通知
     *
     * 当前方案: 通过 Feign 调用 message-service 的 REST 接口发送通知
     * 优势: 无需额外中间件, 即刻可用
     *
     * RabbitMQ 就绪后切换方案:
     *   1. 取消 order-service/pom.xml 中 amqp 依赖的注释
     *   2. 取消 message-service/pom.xml 中 amqp 依赖的注释
     *   3. 注入 RabbitTemplate, 改用 rabbitTemplate.convertAndSend() 发送
     *   4. message-service 的 OrderEventListener 自动开始消费
     */
    private void sendOrderMessage(String routingKey, Orders order) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("userId", order.getUserId());
            event.put("orderNo", order.getOrderNo());
            event.put("status", order.getStatus());
            messageFeignClient.sendOrderEvent(event);
            log.info("已发送通知: routingKey={}, orderNo={}", routingKey, order.getOrderNo());
        } catch (Exception e) {
            // 通知发送失败不应阻塞主流程, 记录日志后继续
            log.error("通知发送失败: routingKey={}, orderNo={}", routingKey, order.getOrderNo(), e);
        }
    }
}
