package com.campuseats.order.feign;

import com.campuseats.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 用户服务降级工厂
 *
 * 为什么需要降级?
 * 微服务之间通过网络调用, 网络抖动、目标服务宕机、负载过高都会导致调用失败,
 * 如果没有降级机制, 线程会一直阻塞等待, 最终耗尽线程池导致整个服务不可用 (级联故障/雪崩)
 *
 * FallbackFactory 比直接 fallback 更好: 可以拿到异常信息并记录日志, 便于排查问题
 */
@Slf4j
@Component
public class UserFeignFallbackFactory implements FallbackFactory<UserFeignClient> {

    @Override
    public UserFeignClient create(Throwable cause) {
        log.error("用户服务调用失败, 触发降级逻辑, 异常信息: {}", cause.getMessage());
        return new UserFeignClient() {
            @Override
            public Result<Map<String, Object>> getUserById(Long id) {
                // 返回503表示服务暂不可用, 前端可据此展示友好提示
                return Result.fail(503, "用户服务暂不可用, 请稍后重试");
            }
        };
    }
}
