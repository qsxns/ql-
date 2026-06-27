package com.campuseats.order.feign;

import com.campuseats.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 商家服务降级工厂
 * 断路器触发后使用此降级逻辑, 快速返回友好错误信息
 */
@Slf4j
@Component
public class MerchantFeignFallbackFactory implements FallbackFactory<MerchantFeignClient> {

    @Override
    public MerchantFeignClient create(Throwable cause) {
        log.error("商家服务调用失败, 触发降级逻辑, 异常信息: {}", cause.getMessage());
        return new MerchantFeignClient() {
            @Override
            public Result<Map<String, Object>> getMenuItemById(Long id) {
                return Result.fail(503, "商家服务暂不可用, 请稍后重试");
            }

            @Override
            public Result<?> deductStock(Map<String, Object> body) {
                return Result.fail(503, "商家服务暂不可用, 库存扣减失败");
            }

            @Override
            public Result<?> rollbackStock(Map<String, Object> body) {
                return Result.fail(503, "商家服务暂不可用, 库存回滚失败");
            }
        };
    }
}
