package com.campuseats.order.controller;

import com.campuseats.common.Result;
import com.campuseats.order.entity.Orders;
import com.campuseats.order.service.OrderService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单控制器 —— 订单全生命周期的 REST API
 *
 * 为什么 controller 只做参数转换和调用 service?
 * Controller 层职责是接收HTTP请求、参数校验、调用service、返回统一Result,
 * 业务逻辑全部在 service 层, 这样 service 可以脱离 Web 层独立测试,
 * 也方便以后换通信协议(如gRPC)时复用业务逻辑
 */
@Slf4j
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 用户下单
     * POST /api/order/place
     *
     * 请求体示例:
     * {
     *   "userId": 1,
     *   "merchantId": 10,
     *   "addressDetail": "XX大学XX宿舍楼XXX室",
     *   "remark": "不要辣",
     *   "items": [
     *     { "menuItemId": 100, "quantity": 2 },
     *     { "menuItemId": 101, "quantity": 1 }
     *   ]
     * }
     */
    @PostMapping("/place")
    public Result<Orders> placeOrder(@RequestBody PlaceOrderRequest request) {
        log.info("收到下单请求: userId={}, merchantId={}, 商品数={}",
                request.getUserId(), request.getMerchantId(),
                request.getItems() != null ? request.getItems().size() : 0);

        // 将请求对象转为 service 需要的 Map 格式
        Map<String, Object> serviceRequest = new HashMap<>();
        serviceRequest.put("userId", request.getUserId());
        serviceRequest.put("merchantId", request.getMerchantId());
        serviceRequest.put("addressDetail", request.getAddressDetail());
        serviceRequest.put("remark", request.getRemark());

        // 转换商品列表
        List<Map<String, Object>> itemMaps = request.getItems().stream().map(item -> {
            Map<String, Object> map = new HashMap<>();
            map.put("menuItemId", item.getMenuItemId());
            map.put("quantity", item.getQuantity());
            return map;
        }).toList();
        serviceRequest.put("items", itemMaps);

        Orders order = orderService.placeOrder(serviceRequest);
        return Result.ok("下单成功", order);
    }

    /**
     * 用户取消订单
     * PUT /api/order/{id}/cancel?userId={userId}
     */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id,
                                     @RequestParam Long userId) {
        log.info("取消订单: orderId={}, userId={}", id, userId);
        orderService.cancelOrder(id, userId);
        return Result.ok("取消成功", null);
    }

    /**
     * 商家接单
     * PUT /api/order/{id}/accept
     */
    @PutMapping("/{id}/accept")
    public Result<Void> merchantAccept(@PathVariable Long id) {
        log.info("商家接单: orderId={}", id);
        orderService.merchantAccept(id);
        return Result.ok("已接单", null);
    }

    /**
     * 商家备餐完成
     * PUT /api/order/{id}/prepare
     */
    @PutMapping("/{id}/prepare")
    public Result<Void> merchantPrepare(@PathVariable Long id) {
        log.info("备餐完成: orderId={}", id);
        orderService.merchantPrepare(id);
        return Result.ok("备餐完成", null);
    }

    /**
     * 骑手接单
     * PUT /api/order/{id}/rider-accept?riderId={riderId}
     */
    @PutMapping("/{id}/rider-accept")
    public Result<Void> riderAccept(@PathVariable Long id,
                                     @RequestParam Long riderId) {
        log.info("骑手接单: orderId={}, riderId={}", id, riderId);
        orderService.riderAccept(id, riderId);
        return Result.ok("骑手已接单", null);
    }

    /**
     * 骑手开始配送
     * PUT /api/order/{id}/delivering
     */
    @PutMapping("/{id}/delivering")
    public Result<Void> startDelivery(@PathVariable Long id,
                                       @RequestParam Long riderId) {
        log.info("开始配送: orderId={}, riderId={}", id, riderId);
        orderService.startDelivery(id, riderId);
        return Result.ok("开始配送", null);
    }

    /**
     * 骑手确认送达
     * PUT /api/order/{id}/delivered
     */
    @PutMapping("/{id}/delivered")
    public Result<Void> confirmDelivered(@PathVariable Long id,
                                          @RequestParam Long riderId) {
        log.info("确认送达: orderId={}, riderId={}", id, riderId);
        orderService.confirmDelivered(id, riderId);
        return Result.ok("已送达", null);
    }

    /**
     * 订单追踪 —— 用户查看订单当前状态
     * GET /api/order/{id}/track
     */
    @GetMapping("/{id}/track")
    public Result<Orders> getOrderById(@PathVariable Long id) {
        Orders order = orderService.getOrderById(id);
        return Result.ok(order);
    }

    /**
     * 查询某用户的所有订单
     * GET /api/order/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public Result<List<Orders>> getOrdersByUser(@PathVariable Long userId) {
        List<Orders> orders = orderService.getOrdersByUser(userId);
        return Result.ok(orders);
    }

    /**
     * 查询某商家的所有订单
     * GET /api/order/merchant/{merchantId}
     */
    @GetMapping("/merchant/{merchantId}")
    public Result<List<Orders>> getOrdersByMerchant(@PathVariable Long merchantId) {
        List<Orders> orders = orderService.getOrdersByMerchant(merchantId);
        return Result.ok(orders);
    }

    /**
     * 查询某骑手的关联订单
     * GET /api/order/rider/{riderId}
     */
    @GetMapping("/rider/{riderId}")
    public Result<List<Orders>> getOrdersByRider(@PathVariable Long riderId) {
        List<Orders> orders = orderService.getOrdersByRider(riderId);
        return Result.ok(orders);
    }

    // ==================== 内部请求类 ====================

    /**
     * 下单请求 DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlaceOrderRequest {
        /** 下单用户ID */
        private Long userId;
        /** 商家ID */
        private Long merchantId;
        /** 配送地址详情 */
        private String addressDetail;
        /** 订单备注 */
        private String remark;
        /** 商品列表 */
        private List<OrderItemRequest> items;
    }

    /**
     * 下单商品明细请求 DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemRequest {
        /** 菜单项ID */
        private Long menuItemId;
        /** 购买数量 */
        private Integer quantity;
    }
}
