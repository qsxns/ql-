package com.campuseats.message.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.common.exception.BusinessException;
import com.campuseats.message.entity.Notification;
import com.campuseats.message.mapper.NotificationMapper;
import com.campuseats.message.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 消息通知业务逻辑实现类
 */
@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private NotificationMapper notificationMapper;

    /**
     * 查询用户的所有通知
     * 使用LambdaQueryWrapper构造查询条件, 按创建时间倒序
     * 最新的通知在最上面, 用户体验更好
     */
    @Override
    public List<Notification> getNotificationsByUser(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)              // 筛选指定用户
               .orderByDesc(Notification::getCreatedAt);         // 按创建时间倒序
        return notificationMapper.selectList(wrapper);
    }

    /**
     * 标记通知为已读
     * 先查后改, 确保通知存在
     */
    @Override
    public void markAsRead(Long notificationId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null) {
            throw new BusinessException("通知不存在, ID: " + notificationId);
        }
        notification.setIsRead(1);  // 1表示已读
        notificationMapper.updateById(notification);
    }
}
