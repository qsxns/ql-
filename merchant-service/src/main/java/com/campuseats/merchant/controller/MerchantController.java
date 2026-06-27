package com.campuseats.merchant.controller;

import com.campuseats.common.Result;
import com.campuseats.merchant.entity.Category;
import com.campuseats.merchant.entity.Merchant;
import com.campuseats.merchant.entity.MenuItem;
import com.campuseats.merchant.service.MerchantService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 商家服务控制器
 * 提供商家信息、菜单、库存相关的 REST 接口
 */
@RestController
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
public class MerchantController {

    private final MerchantService merchantService;

    /**
     * 根据ID查询商家信息
     * GET /api/merchant/{id}
     */
    @GetMapping("/{id}")
    public Result<Merchant> getMerchantById(@PathVariable Long id) {
        Merchant merchant = merchantService.getMerchantById(id);
        return Result.ok(merchant);
    }

    /**
     * 查询商家完整菜单 (含分类及菜品)
     * GET /api/merchant/{id}/menu
     */
    @GetMapping("/{id}/menu")
    public Result<List<Category>> getMenuByMerchantId(@PathVariable Long id) {
        List<Category> menu = merchantService.getMenuByMerchantId(id);
        return Result.ok(menu);
    }

    /**
     * 根据ID查询单个菜品详情
     * GET /api/merchant/menu-item/{id}
     */
    @GetMapping("/menu-item/{id}")
    public Result<MenuItem> getMenuItemById(@PathVariable Long id) {
        MenuItem menuItem = merchantService.getMenuItemById(id);
        return Result.ok(menuItem);
    }

    /**
     * 扣减库存 (下单时由订单服务调用)
     * PUT /api/merchant/inventory/deduct
     * 请求体: { "menuItemId": 1, "quantity": 2 }
     */
    @PutMapping("/inventory/deduct")
    public Result<String> deductStock(@RequestBody Map<String, Object> body) {
        Long menuItemId = Long.valueOf(body.get("menuItemId").toString());
        Integer quantity = Integer.valueOf(body.get("quantity").toString());
        merchantService.updateStock(menuItemId, quantity);
        return Result.ok("库存扣减成功");
    }

    /**
     * 回滚库存 (订单取消时由订单服务调用)
     * PUT /api/merchant/inventory/rollback
     * 请求体: { "menuItemId": 1, "quantity": 2 }
     */
    @PutMapping("/inventory/rollback")
    public Result<String> rollbackStock(@RequestBody Map<String, Object> body) {
        Long menuItemId = Long.valueOf(body.get("menuItemId").toString());
        Integer quantity = Integer.valueOf(body.get("quantity").toString());
        merchantService.rollbackStock(menuItemId, quantity);
        return Result.ok("库存回滚成功");
    }
}
