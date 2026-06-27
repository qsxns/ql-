package com.campuseats.order.feign;

import com.campuseats.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * 骑手服务 Feign 客户端
 *
 * 为什么通过 Feign 管理骑手状态?
 * 骑手信息和状态由 rider-service 独立管理, order-service 只负责订单与骑手的关联,
 * 通过 Feign 调用 rider-service 的接口来获取可用骑手和更新骑手状态,
 * 保持服务职责单一 (Single Responsibility)
 */
@FeignClient(
    name = "rider-service",
    fallbackFactory = RiderFeignFallbackFactory.class
)
public interface RiderFeignClient {

    /**
     * 获取当前所有可接单的骑手列表
     */
    @GetMapping("/api/rider/available")
    Result<List<Map<String, Object>>> getAvailableRiders();

    /**
     * 更新骑手状态 (ONLINE / BUSY / OFFLINE)
     */
    @PutMapping("/api/rider/status")
    Result<?> updateStatus(@RequestBody Map<String, Object> body);
}
