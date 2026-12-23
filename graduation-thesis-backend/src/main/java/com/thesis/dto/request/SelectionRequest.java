package com.thesis.dto.request;

public class SelectionRequest {
    private Integer studentId;
    private Integer projectId;
    private Integer teacherId;
    private String status; // ACTIVE, COMPLETED, CANCELLED

    // Getters and Setters
    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }

    public Integer getProjectId() { return projectId; }
    public void setProjectId(Integer projectId) { this.projectId = projectId; }

    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
