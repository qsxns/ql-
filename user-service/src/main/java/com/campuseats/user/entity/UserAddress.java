package com.campuseats.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 收货地址实体 —— 映射 campus_user 库的 user_address 表
 * 一个用户可以有多个收货地址, 通过 is_default 标记默认地址
 */
@Data
@TableName("user_address")
public class UserAddress {

    /** 地址ID, 数据库自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属用户ID, 外键关联 user 表 */
    private Long userId;

    /** 详细地址描述(如: 3号宿舍楼501) */
    private String addressDetail;

    /** 联系人姓名 */
    private String contactName;

    /** 联系电话 */
    private String contactPhone;

    /** 是否默认地址: 0=否, 1=是 */
    private Integer isDefault;
}
