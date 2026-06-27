package com.campuseats.order.feign;

import com.campuseats.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * 消息服务 Feign 客户端
 *
 * 当 RabbitMQ 环境不可用时, 通过 Feign 直接调用 message-service 的 REST 接口来发送通知
 * 实现了与 RabbitMQ 同样的解耦效果 —— order-service 不需要知道通知的具体实现
 *
 * 恢复 RabbitMQ 后: 只需删除此 Feign 调用, 恢复 RabbitTemplate 发送即可, 消息格式和内容不变
 */
@FeignClient(name = "message-service")
public interface MessageFeignClient {

    /** 发送订单事件通知, message-service 内部生成通知文案并存库 */
    @PostMapping("/api/message/event")
    Result<?> sendOrderEvent(@RequestBody Map<String, Object> orderEvent);
}
