package com.thesis.service;

import com.thesis.Entity.Notification;
import java.util.List;
import java.util.Map;

public interface NotificationService {

    // 创建通知
    Notification createNotification(Notification notification);

    // 批量创建通知
    List<Notification> createNotifications(List<Notification> notifications);

    // 获取用户通知
    List<Notification> getNotificationsByUserId(Integer userId);

    // 获取用户未读通知
    List<Notification> getUnreadNotifications(Integer userId);

    // 标记通知为已读
    boolean markAsRead(Integer notificationId);

    // 标记所有通知为已读
    boolean markAllAsRead(Integer userId);

    // 删除通知
    boolean deleteNotification(Integer id);

    // 统计未读通知数量
    long countUnreadNotifications(Integer userId);

    // 发送系统通知
    void sendSystemNotification(Integer userId, String title, String content);

    // 发送申请结果通知
    void sendApplicationNotification(Integer userId, String title, String content);
}
