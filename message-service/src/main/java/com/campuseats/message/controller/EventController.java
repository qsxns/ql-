package com.campuseats.message.controller;

import com.campuseats.common.Result;
import com.campuseats.message.entity.Notification;
import com.campuseats.message.mapper.NotificationMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 消息事件接收接口
 *
 * 当 RabbitMQ 不可用时, order-service 通过 Feign 调用此接口来传递订单事件
 * 当 RabbitMQ 可用时, OrderEventListener 替代此接口接收消息, 接口仍可保留作为备用
 */
@Slf4j
@RestController
@RequestMapping("/api/message")
public class EventController {

    @Autowired
    private NotificationMapper notificationMapper;

    /**
     * 接收订单事件并生成通知
     * order-service 下单/状态变更时调用
     */
    @PostMapping("/event")
    public Result<?> receiveOrderEvent(@RequestBody Map<String, Object> event) {
        log.info("收到订单事件: {}", event);

        Long userId = Long.valueOf(event.get("userId").toString());
        String orderNo = (String) event.get("orderNo");
        String status = (String) event.get("status");

        String title = "";
        String content = "";

        switch (status) {
            case "PAID":
                title = "下单成功"; content = "订单" + orderNo + "已提交, 等待商家接单"; break;
            case "MERCHANT_ACCEPTED":
                title = "商家已接单"; content = "订单" + orderNo + "已被商家接单, 正在准备中"; break;
            case "RIDER_ACCEPTED":
                title = "骑手已接单"; content = "骑手已接单, 准备取餐配送"; break;
            case "DELIVERING":
                title = "配送中"; content = "订单" + orderNo + "正在配送中"; break;
            case "DELIVERED":
                title = "已送达"; content = "订单" + orderNo + "已送达, 请查收"; break;
            default:
                return Result.ok();
        }

        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType("ORDER");
        notification.setIsRead(0);
        notificationMapper.insert(notification);

        log.info("通知已保存: {} -> 用户{}", title, userId);
        return Result.ok("通知已发送");
    }
}
