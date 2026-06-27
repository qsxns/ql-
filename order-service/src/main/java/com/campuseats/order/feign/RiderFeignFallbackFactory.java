package com.campuseats.order.feign;

import com.campuseats.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 骑手服务降级工厂
 */
@Slf4j
@Component
public class RiderFeignFallbackFactory implements FallbackFactory<RiderFeignClient> {

    @Override
    public RiderFeignClient create(Throwable cause) {
        log.error("骑手服务调用失败, 触发降级逻辑, 异常信息: {}", cause.getMessage());
        return new RiderFeignClient() {
            @Override
            public Result<List<Map<String, Object>>> getAvailableRiders() {
                return Result.fail(503, "骑手服务暂不可用, 请稍后重试");
            }

            @Override
            public Result<?> updateStatus(Map<String, Object> body) {
                return Result.fail(503, "骑手服务暂不可用, 状态更新失败");
            }
        };
    }
}
