package com.campuseats.merchant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 菜品分类实体类 —— 映射 category 表
 */
@Data
@TableName("category")
public class Category {

    /** 分类ID, 自增主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属商家ID */
    private Long merchantId;

    /** 分类名称 (如: 米饭、面条、饮品) */
    private String name;

    /** 排序字段, 数值越小越靠前 */
    private Integer sort;
}
