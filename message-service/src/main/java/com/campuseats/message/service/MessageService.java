package com.campuseats.message.service;

import com.campuseats.message.entity.Notification;

import java.util.List;

/**
 * 消息通知业务逻辑接口
 */
public interface MessageService {

    /**
     * 根据用户ID查询所有通知
     * 按创建时间倒序排列, 最新的通知在最前面
     * @param userId 用户ID
     * @return 通知列表
     */
    List<Notification> getNotificationsByUser(Long userId);

    /**
     * 将指定通知标记为已读
     * @param notificationId 通知ID
     */
    void markAsRead(Long notificationId);
}
