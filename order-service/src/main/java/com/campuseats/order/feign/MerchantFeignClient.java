package com.campuseats.order.feign;

import com.campuseats.common.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * 商家服务 Feign 客户端
 *
 * 为什么通过 Feign 调用 merchant-service 获取菜单信息?
 * order-service 不存储菜单数据(价格、名称等), 这样避免了数据冗余和一致性问题,
 * 下单时实时从 merchant-service 拉取最新信息, 同时将价格快照存到 order_item,
 * 既保证了交易准确性, 又避免了跨服务数据依赖
 *
 * 为什么配置 CircuitBreaker (断路器)?
 * 如果 merchant-service 响应变慢或宕机, 没有断路器的话,
 * order-service 的线程会一直等待Feign调用超时, 连接池很快被占满,
 * 导致整个 order-service 也无法响应新的下单请求 —— 这就是级联故障
 * 断路器检测到失败率过高后直接熔断, 新请求快速返回降级结果, 保护自身资源
 */
@FeignClient(
    name = "merchant-service",
    fallbackFactory = MerchantFeignFallbackFactory.class
)
public interface MerchantFeignClient {

    /**
     * 获取菜单项详情(含实时价格) —— 下单时校验商品存在并获取价格快照
     */
    @GetMapping("/api/merchant/menu-item/{id}")
    Result<Map<String, Object>> getMenuItemById(@PathVariable("id") Long id);

    /**
     * 扣减库存
     * 为什么用MySQL行锁?
     * UPDATE stock = stock - N WHERE stock >= N 这条SQL在InnoDB中会对匹配的行加排他锁,
     * 即使高并发场景下, 同一商品的扣减也是串行执行的, 天然防止超卖, 无需分布式锁
     */
    @PutMapping("/api/merchant/inventory/deduct")
    Result<?> deductStock(@RequestBody Map<String, Object> body);

    /**
     * 回滚库存 —— 订单取消或下单失败时, 必须把已扣减的库存加回去
     */
    @PutMapping("/api/merchant/inventory/rollback")
    Result<?> rollbackStock(@RequestBody Map<String, Object> body);
}
