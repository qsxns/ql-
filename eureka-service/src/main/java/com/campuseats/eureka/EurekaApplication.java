package com.campuseats.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka 注册中心 —— 服务注册与发现
 *
 * 核心概念:
 * - Eureka Server: 注册中心, 所有微服务启动时向此处注册自己的地址(IP+端口)
 * - Eureka Client: 各微服务, 启动时注册自己, 定期发送心跳续约(默认30秒)
 * - 服务发现: 调用方从 Eureka Server 获取目标服务的实例列表, 配合 LoadBalancer 做负载均衡
 * - 自我保护: Eureka 默认开启, 当心跳丢失的服务超过阈值时不再剔除, 防止网络分区导致误删
 */
@SpringBootApplication
@EnableEurekaServer  // 开启 Eureka 服务端, 此注解让当前应用成为注册中心
public class EurekaApplication {
    public static void main(String[] args) {
        SpringApplication.run(EurekaApplication.class, args);
    }
}
