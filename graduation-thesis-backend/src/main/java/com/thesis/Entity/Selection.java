package com.thesis.Entity;


import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "selections")
public class Selection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "student_id", nullable = false, unique = true)
    private Integer studentId;

    @Column(name = "student_name", length = 50)
    private String studentName;

    @Column(name = "project_id", nullable = false)
    private Integer projectId;

    @Column(name = "project_title", length = 200)
    private String projectTitle;

    @Column(name = "teacher_id", nullable = false)
    private Integer teacherId;

    @Column(name = "teacher_name", length = 50)
    private String teacherName;

    @Column(name = "status", length = 20)
    private String status = "SELECTED";

    @Column(name = "selection_date")
    private LocalDateTime selectionDate;

    @Column(name = "finalized_by")
    private Integer finalizedBy;

    @Column(name = "finalized_at")
    private LocalDateTime finalizedAt;

    // 构造函数
    public Selection() {
        this.selectionDate = LocalDateTime.now();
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

    public Integer getTeacherId() { return teacherId; }
    public void setTeacherId(Integer teacherId) { this.teacherId = teacherId; }

    public String getTeacherName() { return teacherName; }
    public void setTeacherName(String teacherName) { this.teacherName = teacherName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getSelectionDate() { return selectionDate; }
    public void setSelectionDate(LocalDateTime selectionDate) { this.selectionDate = selectionDate; }

    public Integer getFinalizedBy() { return finalizedBy; }
    public void setFinalizedBy(Integer finalizedBy) { this.finalizedBy = finalizedBy; }

    public LocalDateTime getFinalizedAt() { return finalizedAt; }
    public void setFinalizedAt(LocalDateTime finalizedAt) { this.finalizedAt = finalizedAt; }

    // 业务方法
    public boolean isSelected() {
        return "SELECTED".equals(status);
    }

    public boolean isInProgress() {
        return "IN_PROGRESS".equals(status);
    }

    public boolean isCompleted() {
        return "COMPLETED".equals(status);
    }

    public boolean isTerminated() {
        return "TERMINATED".equals(status);
    }

    public void startProgress() {
        this.status = "IN_PROGRESS";
    }

    public void complete() {
        this.status = "COMPLETED";
    }

    public void terminate() {
        this.status = "TERMINATED";
    }

    public void finalizeSelection(Integer finalizedByUserId) {
        this.finalizedBy = finalizedByUserId;
        this.finalizedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Selection{" +
                "id=" + id +
                ", studentId=" + studentId +
                ", projectId=" + projectId +
                ", status='" + status + '\'' +
                '}';
    }
}