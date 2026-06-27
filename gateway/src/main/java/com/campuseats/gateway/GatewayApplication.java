package com.campuseats.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API 网关入口
 *
 * 核心概念:
 * 1. 路由(Route): 将外部请求映射到内部微服务
 * 2. 谓词(Predicate): 匹配条件, 如 Path=/api/user/** 表示路径匹配
 * 3. 过滤器(Filter): 请求转发前后的处理, 如添加请求头、鉴权等
 * 4. lb:// 协议: 从 Nacos 获取服务实例列表, 使用 LoadBalancer 选择一台发送请求
 *
 * 负载均衡策略(默认轮询):
 * - 同一服务部署多台时, 请求会轮流分发到不同实例
 * - 配合 Nacos 的健康检查, 自动剔除不健康的实例
 */
@SpringBootApplication
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
