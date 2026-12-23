package com.thesis.Enum;


public enum SelectionStatus {
    SELECTED("已选定"),
    IN_PROGRESS("进行中"),
    COMPLETED("已完成"),
    TERMINATED("已终止");

    private final String description;

    SelectionStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}