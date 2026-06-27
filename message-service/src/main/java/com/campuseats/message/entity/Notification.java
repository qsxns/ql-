package com.campuseats.message.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 通知实体类
 * 对应数据库 campus_message.notification 表
 * type枚举: ORDER(订单通知)、SYSTEM(系统通知)
 * 每一条订单状态变更都会生成一条通知记录, 持久化到数据库,
 * 用户即使当时不在线, 之后打开App依然能查看历史通知
 */
@Data
@TableName("notification")
public class Notification {

    /** 通知ID, 自增主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 接收通知的用户ID */
    private Long userId;

    /** 通知标题 (如: "下单成功", "骑手已接单") */
    private String title;

    /** 通知内容详情 (如: "订单20240001已提交, 等待商家接单") */
    private String content;

    /**
     * 通知类型
     * ORDER  - 订单状态变更通知 (由RabbitMQ异步触发)
     * SYSTEM - 系统公告通知
     */
    private String type;

    /** 是否已读: 0未读, 1已读 */
    private Integer isRead;

    /** 通知创建时间 */
    private LocalDateTime createdAt;
}
