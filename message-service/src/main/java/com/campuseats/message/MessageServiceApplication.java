package com.campuseats.message;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 消息通知微服务启动类
 * - 监听RabbitMQ队列, 异步处理订单事件并生成通知
 * - 提供通知查询接口, 用户可在App中查看历史通知
 */
@SpringBootApplication
@MapperScan("com.campuseats.message.mapper")
@ComponentScan({"com.campuseats.message", "com.campuseats.common"})
public class MessageServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MessageServiceApplication.class, args);
    }
}
