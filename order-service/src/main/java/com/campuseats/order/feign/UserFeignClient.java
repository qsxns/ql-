package com.campuseats.order.feign;

import com.campuseats.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * 用户服务 Feign 客户端
 *
 * 为什么使用 Feign?
 * 微服务架构下, 各服务部署在不同进程甚至不同服务器上,
 * Feign 让我们像调用本地接口一样调用远程服务, 底层自动通过 Nacos 发现服务地址,
 * 无需手动拼接 URL 或管理 IP 地址, 配合 LoadBalancer 还能实现客户端负载均衡
 *
 * fallbackFactory: 当 user-service 不可用时, 由 UserFeignFallbackFactory 提供降级逻辑,
 * 避免调用方阻塞等待, 实现快速失败 (fail-fast)
 */
@FeignClient(
    name = "user-service",
    fallbackFactory = UserFeignFallbackFactory.class
)
public interface UserFeignClient {

    /**
     * 根据用户ID获取用户信息
     * 对应 user-service 的 GET /api/user/{id} 接口
     */
    @GetMapping("/api/user/{id}")
    Result<Map<String, Object>> getUserById(@PathVariable("id") Long id);
}
