package com.campuseats.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campuseats.message.entity.Notification;
import org.apache.ibatis.annotations.Mapper;

/**
 * 通知数据访问层
 * 继承BaseMapper获得CRUD能力, 无需手写SQL
 */
@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
}
