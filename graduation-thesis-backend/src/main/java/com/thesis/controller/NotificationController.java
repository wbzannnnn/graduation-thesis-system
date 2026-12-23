package com.thesis.controller;

import com.thesis.Entity.Notification;
import com.thesis.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    // 创建通知
    @PostMapping
    public ResponseEntity<?> createNotification(@RequestBody Notification notification) {
        try {
            Notification created = notificationService.createNotification(notification);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 批量创建通知
    @PostMapping("/batch")
    public ResponseEntity<?> createNotifications(@RequestBody List<Notification> notifications) {
        try {
            List<Notification> created = notificationService.createNotifications(notifications);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取用户通知
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getNotificationsByUser(@PathVariable Integer userId) {
        try {
            List<Notification> notifications = notificationService.getNotificationsByUserId(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取用户未读通知
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<?> getUnreadNotifications(@PathVariable Integer userId) {
        try {
            List<Notification> notifications = notificationService.getUnreadNotifications(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 标记通知为已读
    @PutMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Integer id) {
        try {
            boolean success = notificationService.markAsRead(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "标记成功" : "标记失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 标记用户所有通知为已读
    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<?> markAllAsRead(@PathVariable Integer userId) {
        try {
            boolean success = notificationService.markAllAsRead(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "全部标记成功" : "标记失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 删除通知
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteNotification(@PathVariable Integer id) {
        try {
            boolean success = notificationService.deleteNotification(id);
            Map<String, Object> response = new HashMap<>();
            response.put("success", success);
            response.put("message", success ? "删除成功" : "删除失败");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 统计未读通知数量
    @GetMapping("/user/{userId}/unread-count")
    public ResponseEntity<?> countUnreadNotifications(@PathVariable Integer userId) {
        try {
            long count = notificationService.countUnreadNotifications(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("count", count);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 发送系统通知
    @PostMapping("/system")
    public ResponseEntity<?> sendSystemNotification(
            @RequestParam Integer userId,
            @RequestParam String title,
            @RequestParam String content) {
        try {
            notificationService.sendSystemNotification(userId, title, content);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "系统通知发送成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 发送申请通知
    @PostMapping("/application")
    public ResponseEntity<?> sendApplicationNotification(
            @RequestParam Integer userId,
            @RequestParam String title,
            @RequestParam String content) {
        try {
            notificationService.sendApplicationNotification(userId, title, content);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "申请通知发送成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}