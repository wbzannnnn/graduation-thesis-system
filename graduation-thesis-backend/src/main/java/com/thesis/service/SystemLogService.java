package com.thesis.service;

import com.thesis.Entity.SystemLog;
import java.util.List;

public interface SystemLogService {

    // 记录日志
    SystemLog log(SystemLog log);

    // 记录用户操作日志
    SystemLog logUserAction(Integer userId, String username, String action, String module, String description);

    // 获取用户日志
    List<SystemLog> getLogsByUserId(Integer userId);

    // 获取模块日志
    List<SystemLog> getLogsByModule(String module);

    // 获取时间范围日志
    List<SystemLog> getLogsByTimeRange(String startTime, String endTime);

    // 获取最新日志
    List<SystemLog> getLatestLogs(int limit);

    // 数据备份日志
    SystemLog logBackup(String backupType, String description, Integer userId);

    // 数据恢复日志
    SystemLog logRestore(String restoreType, String description, Integer userId);
}
