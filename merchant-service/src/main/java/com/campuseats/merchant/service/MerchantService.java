package com.campuseats.merchant.service;

import com.campuseats.merchant.entity.Category;
import com.campuseats.merchant.entity.Merchant;
import com.campuseats.merchant.entity.MenuItem;

import java.util.List;

/**
 * 商家服务接口
 * 提供商家信息查询、菜单查询、库存管理等功能
 */
public interface MerchantService {

    /**
     * 根据ID查询商家信息
     *
     * @param id 商家ID
     * @return 商家实体
     */
    Merchant getMerchantById(Long id);

    /**
     * 查询商家的完整菜单 (分类 + 每个分类下的菜品)
     *
     * @param merchantId 商家ID
     * @return 分类列表, 每个分类包含其下的菜品列表
     */
    List<Category> getMenuByMerchantId(Long merchantId);

    /**
     * 根据ID查询单个菜品
     *
     * @param id 菜品ID
     * @return 菜品实体
     */
    MenuItem getMenuItemById(Long id);

    /**
     * 扣减库存 (下单时调用)
     * 库存不足时抛出 BusinessException
     *
     * @param menuItemId 菜品ID
     * @param quantity   扣减数量
     */
    void updateStock(Long menuItemId, Integer quantity);

    /**
     * 回滚库存 (订单取消时调用)
     * 将之前扣减的库存加回去
     *
     * @param menuItemId 菜品ID
     * @param quantity   回滚数量
     */
    void rollbackStock(Long menuItemId, Integer quantity);
}
