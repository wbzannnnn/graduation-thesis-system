package com.thesis.service.impl;

import com.thesis.Entity.Notification;
import com.thesis.Repository.NotificationRepository;
import com.thesis.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Override
    public Notification createNotification(Notification notification) {
        // 设置默认值
        notification.setCreatedAt(LocalDateTime.now());
        notification.setIsRead(false);

        return notificationRepository.save(notification);
    }

    @Override
    public List<Notification> createNotifications(List<Notification> notifications) {
        // 为每个通知设置默认值
        notifications.forEach(notification -> {
            notification.setCreatedAt(LocalDateTime.now());
            notification.setIsRead(false);
        });

        return notificationRepository.saveAll(notifications);
    }

    @Override
    public List<Notification> getNotificationsByUserId(Integer userId) {
        // 使用按时间倒序的方法
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public List<Notification> getUnreadNotifications(Integer userId) {
        return notificationRepository.findByUserIdAndIsRead(userId, false);
    }

    @Override
    public boolean markAsRead(Integer notificationId) {
        // 使用Repository中的markAsRead方法
        int updated = notificationRepository.markAsRead(notificationId);
        return updated > 0;
    }

    @Override
    public boolean markAllAsRead(Integer userId) {
        // 使用Repository中的markAllAsReadByUserId方法
        int updated = notificationRepository.markAllAsReadByUserId(userId);
        return updated > 0;
    }

    @Override
    public boolean deleteNotification(Integer id) {
        if (notificationRepository.existsById(id)) {
            notificationRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public long countUnreadNotifications(Integer userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Override
    public void sendSystemNotification(Integer userId, String title, String content) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType("SYSTEM");

        createNotification(notification);
    }

    @Override
    public void sendApplicationNotification(Integer userId, String title, String content) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType("APPLICATION");

        createNotification(notification);
    }
}