package com.campuseats.merchant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 商家实体类 —— 映射 merchant 表
 */
@Data
@TableName("merchant")
public class Merchant {

    /** 商家ID, 自增主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联 user 表的用户ID (角色为 MERCHANT) */
    private Long userId;

    /** 店铺名称 */
    private String shopName;

    /** 店铺 logo 图片地址 */
    private String shopLogo;

    /** 营业状态: OPEN / CLOSED */
    private String status;

    /** 店铺评分 */
    private BigDecimal rating;

    /** 营业开始时间 */
    private LocalTime openTime;

    /** 营业结束时间 */
    private LocalTime closeTime;

    /** 记录创建时间 */
    private LocalDateTime createdAt;
}
