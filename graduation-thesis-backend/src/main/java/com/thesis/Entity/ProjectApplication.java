package com.thesis.Entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "project_applications")
public class ProjectApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "student_id", nullable = false)
    private Integer studentId;

    @Column(name = "student_name", length = 50)
    private String studentName;

    @Column(name = "project_id", nullable = false)
    private Integer projectId;

    @Column(name = "project_title", length = 200)
    private String projectTitle;

    @Column(name = "status", length = 20)
    private String status = "PENDING";

    @Column(name = "application_letter", columnDefinition = "TEXT")
    private String applicationLetter;

    @Column(name = "priority")
    private Integer priority = 1;

    @Column(name = "teacher_feedback", columnDefinition = "TEXT")
    private String teacherFeedback;

    @Column(name = "teacher_decision", length = 20)
    private String teacherDecision;

    @Column(name = "applied_at")
    private LocalDateTime appliedAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "is_finalized")
    private Boolean isFinalized = false;

    // 构造函数
    public ProjectApplication() {
        this.appliedAt = LocalDateTime.now();
    }

    // Getter和Setter
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getStudentId() { return studentId; }
    public void setStudentId(Integer studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public Integer getProjectId() { return projectId; }
    public void setProjectId(Integer projectId) { this.projectId = projectId; }

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getApplicationLetter() { return applicationLetter; }
    public void setApplicationLetter(String applicationLetter) { this.applicationLetter = applicationLetter; }

    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }

    public String getTeacherFeedback() { return teacherFeedback; }
    public void setTeacherFeedback(String teacherFeedback) { this.teacherFeedback = teacherFeedback; }

    public String getTeacherDecision() { return teacherDecision; }
    public void setTeacherDecision(String teacherDecision) { this.teacherDecision = teacherDecision; }

    public LocalDateTime getAppliedAt() { return appliedAt; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }

    public Boolean getIsFinalized() { return isFinalized; }
    public void setIsFinalized(Boolean isFinalized) { this.isFinalized = isFinalized; }

    // 业务方法
    public boolean isPending() {
        return "PENDING".equals(status);
    }

    public boolean isApproved() {
        return "APPROVED".equals(status);
    }

    public boolean isRejected() {
        return "REJECTED".equals(status);
    }

    public boolean isWithdrawn() {
        return "WITHDRAWN".equals(status);
    }

    public void approve() {
        this.status = "APPROVED";
        this.reviewedAt = LocalDateTime.now();
    }

    public void reject() {
        this.status = "REJECTED";
        this.reviewedAt = LocalDateTime.now();
    }

    public void withdraw() {
        this.status = "WITHDRAWN";
        this.reviewedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "ProjectApplication{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", projectId=" + projectId +
                ", status='" + status + '\'' +
                '}';
    }
}
