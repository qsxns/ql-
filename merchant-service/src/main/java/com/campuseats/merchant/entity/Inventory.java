package com.campuseats.merchant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 库存实体类 —— 映射 inventory 表
 * 与菜品一对一关系, 便于行级锁控制并发扣减
 */
@Data
@TableName("inventory")
public class Inventory {

    /** 库存记录ID, 自增主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联的菜品ID (一对一) */
    private Long menuItemId;

    /** 当前库存数量 */
    private Integer stock;

    /** 累计已售数量 */
    private Integer soldCount;

    /** 最后更新时间 */
    private LocalDateTime updatedAt;
}
