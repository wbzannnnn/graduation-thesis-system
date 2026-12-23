package com.thesis.Enum;



public enum ProjectStatus {
    PENDING("待审核"),
    APPROVED("已通过"),
    REJECTED("已拒绝"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成"),
    ARCHIVED("已归档");

    private final String description;

    ProjectStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
