package com.campuseats.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体 —— 映射 campus_user 库的 user 表
 * 角色字段: STUDENT(学生)、MERCHANT(商家)、RIDER(骑手)、ADMIN(管理员)
 */
@Data
@TableName("user")
public class User {

    /** 用户ID, 数据库自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名(学号/工号), 登录凭据 */
    private String username;

    /** BCrypt加密后的密码, 原文明文不落库 */
    private String password;

    /** 用户昵称 */
    private String nickname;

    /** 手机号 */
    private String phone;

    /** 用户角色: STUDENT / MERCHANT / RIDER / ADMIN */
    private String role;

    /** 头像URL */
    private String avatar;

    /** 创建时间 */
    private LocalDateTime createdAt;

    /** 更新时间 */
    private LocalDateTime updatedAt;
}
