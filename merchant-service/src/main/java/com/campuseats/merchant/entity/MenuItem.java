package com.campuseats.merchant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 菜品实体类 —— 映射 menu_item 表
 */
@Data
@TableName("menu_item")
public class MenuItem {

    /** 菜品ID, 自增主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属商家ID */
    private Long merchantId;

    /** 所属分类ID */
    private Long categoryId;

    /** 菜品名称 */
    private String name;

    /** 菜品图片地址 */
    private String image;

    /** 单价 */
    private BigDecimal price;

    /** 菜品描述 */
    private String description;

    /** 是否上架: 0-下架, 1-上架 */
    private Integer isAvailable;
}
