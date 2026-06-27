package com.campuseats.message.controller;

import com.campuseats.common.Result;
import com.campuseats.message.entity.Notification;
import com.campuseats.message.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息通知控制器
 * 提供用户通知列表查询和已读标记功能
 */
@RestController
@RequestMapping("/api/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    /**
     * 查询指定用户的所有通知
     * GET /api/message/user/{userId}
     * 按创建时间倒序返回, 最新的排在最前面
     *
     * 典型场景: 用户打开App的消息中心, 看到所有订单状态变更通知
     */
    @GetMapping("/user/{userId}")
    public Result<List<Notification>> getUserNotifications(@PathVariable Long userId) {
        List<Notification> notifications = messageService.getNotificationsByUser(userId);
        return Result.ok(notifications);
    }

    /**
     * 标记通知为已读
     * PUT /api/message/{id}/read
     *
     * 典型场景: 用户点击某条通知后, 前端调用此接口标记为已读,
     * 消息列表中该通知的"未读"小红点消失
     */
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        messageService.markAsRead(id);
        return Result.ok("已读", null);
    }
}
