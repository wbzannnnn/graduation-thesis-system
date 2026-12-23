package com.thesis.controller;

import com.thesis.Entity.SystemLog;
import com.thesis.service.SystemLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system-logs")
public class SystemLogController {

    @Autowired
    private SystemLogService systemLogService;

    // 记录日志
    @PostMapping
    public ResponseEntity<?> log(@RequestBody SystemLog log) {
        try {
            SystemLog created = systemLogService.log(log);
            return ResponseEntity.ok(created);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 记录用户操作日志
    @PostMapping("/user-action")
    public ResponseEntity<?> logUserAction(
            @RequestParam Integer userId,
            @RequestParam String username,
            @RequestParam String action,
            @RequestParam String module,
            @RequestParam(required = false) String description) {
        try {
            SystemLog log = systemLogService.logUserAction(userId, username, action, module, description);
            return ResponseEntity.ok(log);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取用户日志
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getLogsByUserId(@PathVariable Integer userId) {
        try {
            List<SystemLog> logs = systemLogService.getLogsByUserId(userId);
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取模块日志
    @GetMapping("/module/{module}")
    public ResponseEntity<?> getLogsByModule(@PathVariable String module) {
        try {
            List<SystemLog> logs = systemLogService.getLogsByModule(module);
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取时间范围日志
    @GetMapping("/time-range")
    public ResponseEntity<?> getLogsByTimeRange(
            @RequestParam String startTime,
            @RequestParam String endTime) {
        try {
            List<SystemLog> logs = systemLogService.getLogsByTimeRange(startTime, endTime);
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 获取最新日志
    @GetMapping("/latest")
    public ResponseEntity<?> getLatestLogs(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<SystemLog> logs = systemLogService.getLatestLogs(limit);
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 数据备份日志
    @PostMapping("/backup")
    public ResponseEntity<?> logBackup(
            @RequestParam String backupType,
            @RequestParam String description,
            @RequestParam Integer userId) {
        try {
            SystemLog log = systemLogService.logBackup(backupType, description, userId);
            return ResponseEntity.ok(log);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(createErrorResponse(e.getMessage()));
        }
    }

    // 数据恢复日志
    @PostMapping("/restore")
    public ResponseEntity<?> logRestore(
            @RequestParam String restoreType,
            @RequestParam String description,
            @RequestParam Integer userId) {
        try {
            SystemLog log = systemLogService.logRestore(restoreType, description, userId);
            return ResponseEntity.ok(log);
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