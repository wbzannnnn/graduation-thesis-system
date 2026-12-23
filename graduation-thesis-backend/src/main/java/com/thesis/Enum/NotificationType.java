package com.thesis.Enum;


public enum NotificationType {
    SYSTEM("系统通知"),
    APPLICATION("选题申请"),
    SELECTION("双选结果"),
    PROGRESS("进度更新"),
    WARNING("警告提醒");

    private final String description;

    NotificationType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
