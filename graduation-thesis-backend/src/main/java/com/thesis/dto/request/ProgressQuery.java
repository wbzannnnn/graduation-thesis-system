package com.thesis.dto.request;

public class ProgressQuery {private Integer selectionId;
    private Integer studentId;
    private Integer teacherId;
    private Boolean isApproved;

    // Getters and Setters
    public Integer getSelectionId() { return selectionId; }
    public void setSelectionId(Integer selectionId) { this.selectionId = selectionId; }

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }

    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }

    public Boolean getIsApproved() { return isApproved; }
    public void setIsApproved(Boolean isApproved) { this.isApproved = isApproved; }
}
