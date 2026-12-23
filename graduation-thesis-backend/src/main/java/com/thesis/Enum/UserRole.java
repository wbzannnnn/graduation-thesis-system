package com.thesis.Enum;


public enum UserRole {
    STUDENT("学生"),
    TEACHER("教师"),
    ADMIN("系统管理员"),
    COLLEGE_ADMIN("学院管理员");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}