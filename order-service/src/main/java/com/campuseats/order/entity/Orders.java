package com.campuseats.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体 —— 对应 orders 表
 *
 * 订单状态流转:
 *   PENDING_PAYMENT → PAID → MERCHANT_ACCEPTED → PREPARING → RIDER_ACCEPTED → DELIVERING → DELIVERED
 *   任意非终态均可 → CANCELLED
 */
@Data
@TableName("orders")
public class Orders {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单编号 —— 用于展示给用户, 由时间戳+随机数生成, 避免自增ID暴露订单量 */
    private String orderNo;

    /** 下单用户ID */
    private Long userId;

    /** 商家ID */
    private Long merchantId;

    /** 骑手ID —— 骑手接单后赋值 */
    private Long riderId;

    /** 配送地址详情 */
    private String addressDetail;

    /**
     * 订单总金额 —— 下单时根据商品价格快照计算
     * 为什么存快照? 商品价格可能变动, 订单金额必须以成交时刻的价格为准, 保证财务一致性
     */
    private BigDecimal totalAmount;

    /**
     * 订单状态
     * PENDING_PAYMENT  — 待支付
     * PAID             — 已支付
     * MERCHANT_ACCEPTED — 商家已接单
     * PREPARING        — 备餐中
     * RIDER_ACCEPTED   — 骑手已接单
     * DELIVERING       — 配送中
     * DELIVERED        — 已送达
     * CANCELLED        — 已取消
     */
    private String status;

    /** 用户备注 */
    private String remark;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
