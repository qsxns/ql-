package com.campuseats.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单明细实体 —— 对应 order_item 表
 *
 * 为什么存价格快照?
 * 商品价格会随时间变动(促销、调价等), 但订单明细必须记录成交时刻的价格,
 * 这样才能保证退款、结算等后续操作的金额正确 (历史准确性原则)
 */
@Data
@TableName("order_item")
public class OrderItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属订单ID */
    private Long orderId;

    /** 菜单项ID —— 关联merchant-service的menu_item表 */
    private Long menuItemId;

    /** 菜单项名称快照 —— 即使商家后续改名, 历史订单仍显示下单时的名称 */
    private String menuItemName;

    /** 成交价格快照 —— 下单时从merchant-service获取的实时价格 */
    private BigDecimal price;

    /** 购买数量 */
    private Integer quantity;
}
