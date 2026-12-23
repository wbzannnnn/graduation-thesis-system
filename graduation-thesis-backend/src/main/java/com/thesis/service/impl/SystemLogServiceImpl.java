package com.thesis.service.impl;

import com.thesis.Entity.SystemLog;
import com.thesis.Repository.SystemLogRepository;
import com.thesis.service.SystemLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@Transactional
public class SystemLogServiceImpl implements SystemLogService {

    @Autowired
    private SystemLogRepository systemLogRepository;

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public SystemLog log(SystemLog log) {
        // 设置默认值
        log.setCreatedAt(LocalDateTime.now());
        if (log.getStatus() == null) {
            log.setStatus("SUCCESS");
        }

        return systemLogRepository.save(log);
    }

    @Override
    public SystemLog logUserAction(Integer userId, String username, String action, String module, String description) {
        SystemLog log = new SystemLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setAction(action);
        log.setModule(module);
        log.setDescription(description);
        log.setStatus("SUCCESS");

        return this.log(log);
    }

    @Override
    public List<SystemLog> getLogsByUserId(Integer userId) {
        return systemLogRepository.findByUserId(userId);
    }

    @Override
    public List<SystemLog> getLogsByModule(String module) {
        return systemLogRepository.findByModule(module);
    }

    @Override
    public List<SystemLog> getLogsByTimeRange(String startTime, String endTime) {
        try {
            LocalDateTime start = LocalDateTime.parse(startTime, formatter);
            LocalDateTime end = LocalDateTime.parse(endTime, formatter);

            // 获取所有日志然后按时间过滤
            List<SystemLog> allLogs = systemLogRepository.findAll();
            List<SystemLog> filteredLogs = new ArrayList<>();

            for (SystemLog log : allLogs) {
                LocalDateTime logTime = log.getCreatedAt();
                if (logTime != null &&
                        (logTime.isEqual(start) || logTime.isAfter(start)) &&
                        (logTime.isEqual(end) || logTime.isBefore(end))) {
                    filteredLogs.add(log);
                }
            }

            return filteredLogs;
        } catch (DateTimeParseException e) {
            throw new RuntimeException("时间格式错误，请使用 yyyy-MM-dd HH:mm:ss 格式");
        }
    }

    @Override
    public List<SystemLog> getLatestLogs(int limit) {
        List<SystemLog> allLogs = systemLogRepository.findAllByOrderByCreatedAtDesc();

        if (limit >= allLogs.size()) {
            return allLogs;
        }

        List<SystemLog> latestLogs = new ArrayList<>();
        for (int i = 0; i < limit && i < allLogs.size(); i++) {
            latestLogs.add(allLogs.get(i));
        }

        return latestLogs;
    }

    @Override
    public SystemLog logBackup(String backupType, String description, Integer userId) {
        SystemLog log = new SystemLog();
        log.setUserId(userId);
        log.setAction("BACKUP");
        log.setModule("SYSTEM");
        log.setDescription("数据备份 - " + backupType + ": " + description);
        log.setStatus("SUCCESS");

        return this.log(log);
    }

    @Override
    public SystemLog logRestore(String restoreType, String description, Integer userId) {
        SystemLog log = new SystemLog();
        log.setUserId(userId);
        log.setAction("RESTORE");
        log.setModule("SYSTEM");
        log.setDescription("数据恢复 - " + restoreType + ": " + description);
        log.setStatus("SUCCESS");

        return this.log(log);
    }
}