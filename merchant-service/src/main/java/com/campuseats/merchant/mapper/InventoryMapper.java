package com.campuseats.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.merchant.entity.Inventory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 库存 Mapper 接口
 * 包含库存扣减和回滚的自定义 SQL
 */
@Mapper
public interface InventoryMapper extends BaseMapper<Inventory> {

    /**
     * 扣减库存 (下单时调用)
     * 使用 WHERE stock >= #{quantity} 防止超卖, 返回受影响行数
     *
     * @param menuItemId 菜品ID
     * @param quantity   扣减数量
     * @return 受影响的行数 (0表示库存不足)
     */
    @Update("UPDATE inventory SET stock = stock - #{quantity}, sold_count = sold_count + #{quantity} "
            + "WHERE menu_item_id = #{menuItemId} AND stock >= #{quantity}")
    int deductStock(@Param("menuItemId") Long menuItemId, @Param("quantity") Integer quantity);

    /**
     * 回滚库存 (订单取消时调用)
     * 将已扣减的库存加回去
     *
     * @param menuItemId 菜品ID
     * @param quantity   回滚数量
     * @return 受影响的行数
     */
    @Update("UPDATE inventory SET stock = stock + #{quantity}, sold_count = sold_count - #{quantity} "
            + "WHERE menu_item_id = #{menuItemId}")
    int rollbackStock(@Param("menuItemId") Long menuItemId, @Param("quantity") Integer quantity);
}
