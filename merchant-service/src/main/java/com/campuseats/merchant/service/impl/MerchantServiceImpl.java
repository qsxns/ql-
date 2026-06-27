package com.campuseats.merchant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.common.exception.BusinessException;
import com.campuseats.merchant.entity.Category;
import com.campuseats.merchant.entity.Merchant;
import com.campuseats.merchant.entity.MenuItem;
import com.campuseats.merchant.mapper.CategoryMapper;
import com.campuseats.merchant.mapper.InventoryMapper;
import com.campuseats.merchant.mapper.MenuItemMapper;
import com.campuseats.merchant.mapper.MerchantMapper;
import com.campuseats.merchant.service.MerchantService;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 商家服务实现类
 * 实现商家查询、菜单组装、库存扣减与回滚等核心业务逻辑
 */
@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {

    private final MerchantMapper merchantMapper;
    private final CategoryMapper categoryMapper;
    private final MenuItemMapper menuItemMapper;
    private final InventoryMapper inventoryMapper;

    /**
     * 分类 VO —— 继承 Category 实体, 额外携带该分类下的菜品列表
     */
    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class CategoryVO extends Category {
        /** 该分类下的菜品列表 */
        private List<MenuItem> items;
    }

    @Override
    public Merchant getMerchantById(Long id) {
        Merchant merchant = merchantMapper.selectById(id);
        if (merchant == null) {
            throw new BusinessException(404, "商家不存在");
        }
        return merchant;
    }

    /**
     * 查询商家完整菜单:
     * 1. 先查该商家所有分类, 按 sort 升序排列
     * 2. 再逐个分类查对应的上架菜品
     * 3. 组装为 CategoryVO 列表返回
     */
    @Override
    public List<Category> getMenuByMerchantId(Long merchantId) {
        // 1. 查询该商家所有分类, 按排序字段升序
        LambdaQueryWrapper<Category> categoryQuery = new LambdaQueryWrapper<>();
        categoryQuery.eq(Category::getMerchantId, merchantId)
                     .orderByAsc(Category::getSort);
        List<Category> categories = categoryMapper.selectList(categoryQuery);

        // 2. 为每个分类查询其下的上架菜品
        List<Category> result = new ArrayList<>();
        for (Category category : categories) {
            CategoryVO vo = new CategoryVO();
            // 复制分类基础属性
            vo.setId(category.getId());
            vo.setMerchantId(category.getMerchantId());
            vo.setName(category.getName());
            vo.setSort(category.getSort());

            // 3. 查询该分类下所有上架的菜品
            LambdaQueryWrapper<MenuItem> menuQuery = new LambdaQueryWrapper<>();
            menuQuery.eq(MenuItem::getCategoryId, category.getId())
                     .eq(MenuItem::getIsAvailable, 1);  // 只查上架菜品
            List<MenuItem> items = menuItemMapper.selectList(menuQuery);
            vo.setItems(items);

            result.add(vo);
        }
        return result;
    }

    @Override
    public MenuItem getMenuItemById(Long id) {
        MenuItem menuItem = menuItemMapper.selectById(id);
        if (menuItem == null) {
            throw new BusinessException(404, "菜品不存在");
        }
        return menuItem;
    }

    /**
     * 扣减库存 —— 核心并发控制:
     * 使用 UPDATE ... WHERE stock >= #{quantity} 的 CAS 方式,
     * 利用 MySQL 行锁保证原子性, 避免超卖。
     * 如果 affectedRows == 0 说明库存不足, 抛出业务异常。
     */
    @Override
    public void updateStock(Long menuItemId, Integer quantity) {
        // 执行库存扣减, MyBatis-Plus @Update 自动提交
        int affectedRows = inventoryMapper.deductStock(menuItemId, quantity);
        if (affectedRows == 0) {
            // 受影响行数为 0, 说明库存不足或菜品不存在
            throw new BusinessException(400, "库存不足");
        }
    }

    /**
     * 回滚库存 —— 订单取消时调用:
     * 将已扣减的库存和销量恢复回去,
     * 保证最终数据一致性。
     */
    @Override
    public void rollbackStock(Long menuItemId, Integer quantity) {
        inventoryMapper.rollbackStock(menuItemId, quantity);
    }
}
