package com.campuseats.order.service;

import com.campuseats.order.entity.Orders;

import java.util.List;
import java.util.Map;

/**
 * 订单服务接口 —— 定义订单全生命周期的操作方法
 */
public interface OrderService {

    /**
     * 用户下单 —— 核心流程:
     * 1. 通过Feign从merchant-service获取商品价格(价格快照)
     * 2. 通过Feign调用merchant-service扣减库存(MySQL行锁防超卖)
     * 3. 计算总金额, 保存订单和订单明细
     * 4. 发送RabbitMQ消息通知用户下单成功
     *
     * @param request 下单请求(包含用户ID、商家ID、商品列表、备注)
     * @return 创建成功的订单
     */
    Orders placeOrder(Map<String, Object> request);

    /**
     * 用户取消订单
     * 仅允许取消状态为 PAID / MERCHANT_ACCEPTED / PREPARING 的订单
     * 取消后回滚库存, 发送MQ通知
     */
    void cancelOrder(Long orderId, Long userId);

    /** 商家接单: PAID → MERCHANT_ACCEPTED */
    void merchantAccept(Long orderId);

    /** 商家备餐完成: MERCHANT_ACCEPTED → PREPARING */
    void merchantPrepare(Long orderId);

    /** 骑手接单: PREPARING → RIDER_ACCEPTED, 更新骑手状态为 BUSY */
    void riderAccept(Long orderId, Long riderId);

    /** 开始配送: RIDER_ACCEPTED → DELIVERING */
    void startDelivery(Long orderId, Long riderId);

    /** 确认送达: DELIVERING → DELIVERED, 骑手恢复 ONLINE */
    void confirmDelivered(Long orderId, Long riderId);

    /** 根据ID查询订单(含订单明细) */
    Orders getOrderById(Long id);

    /** 查询某用户的所有订单 */
    List<Orders> getOrdersByUser(Long userId);

    /** 查询某商家的所有订单 */
    List<Orders> getOrdersByMerchant(Long merchantId);

    /** 查询某骑手的关联订单 */
    List<Orders> getOrdersByRider(Long riderId);
}
