package com.campuseats.rider.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 骑手实体类
 * 对应数据库 campus_rider.rider 表
 * 状态枚举: OFFLINE(离线)、ONLINE(在线可接单)、BUSY(忙碌配送中)
 */
@Data
@TableName("rider")
public class Rider {

    /** 骑手ID, 自增主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联用户表的用户ID (角色必须为RIDER) */
    private Long userId;

    /** 骑手真实姓名 */
    private String realName;

    /** 骑手联系电话 */
    private String phone;

    /**
     * 骑手当前状态
     * OFFLINE - 离线, 不接单
     * ONLINE  - 在线, 可接单
     * BUSY    - 忙碌, 正在配送中
     */
    private String status;

    /** 骑手评分 (5分制, 保留一位小数) */
    private BigDecimal rating;

    /** 骑手注册时间 */
    private LocalDateTime createdAt;
}
