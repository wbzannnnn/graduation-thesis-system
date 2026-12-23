package com.thesis.Entity;


import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "progress_records")
public class ProgressRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "selection_id", nullable = false)
    private Integer selectionId;

    @Column(name = "milestone", length = 100)
    private String milestone;

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;

    @Column(name = "completion_percentage")
    private Integer completionPercentage = 0;

    @Column(name = "attachment_url", length = 255)
    private String attachmentUrl;

    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;

    @Column(name = "is_approved")
    private Boolean isApproved = false;

    @Column(name = "approved_by")
    private Integer approvedBy;

    @Column(name = "created_by", nullable = false)
    private Integer createdBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // 构造函数
    public ProgressRecord() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getter和Setter
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getSelectionId() { return selectionId; }
    public void setSelectionId(Integer selectionId) { this.selectionId = selectionId; }

    public String getMilestone() { return milestone; }
    public void setMilestone(String milestone) { this.milestone = milestone; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Integer getCompletionPercentage() { return completionPercentage; }
    public void setCompletionPercentage(Integer completionPercentage) {
        this.completionPercentage = completionPercentage;
        if (this.completionPercentage > 100) {
            this.completionPercentage = 100;
        } else if (this.completionPercentage < 0) {
            this.completionPercentage = 0;
        }
    }

    public String getAttachmentUrl() { return attachmentUrl; }
    public void setAttachmentUrl(String attachmentUrl) { this.attachmentUrl = attachmentUrl; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }

    public Boolean getIsApproved() { return isApproved; }
    public void setIsApproved(Boolean isApproved) { this.isApproved = isApproved; }

    public Integer getApprovedBy() { return approvedBy; }
    public void setApprovedBy(Integer approvedBy) { this.approvedBy = approvedBy; }

    public Integer getCreatedBy() { return createdBy; }
    public void setCreatedBy(Integer createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // 业务方法
    public void approve(Integer approvedByUserId) {
        this.isApproved = true;
        this.approvedBy = approvedByUserId;
    }

    public void reject(Integer rejectedByUserId) {
        this.isApproved = false;
        this.approvedBy = rejectedByUserId;
    }

    public boolean isMilestone() {
        return milestone != null && !milestone.trim().isEmpty();
    }

    public String getProgressStatus() {
        if (completionPercentage == null) return "未开始";
        if (completionPercentage == 0) return "未开始";
        if (completionPercentage < 30) return "初期阶段";
        if (completionPercentage < 70) return "进行中";
        if (completionPercentage < 100) return "后期阶段";
        return "已完成";
    }

    @Override
    public String toString() {
        return "ProgressRecord{" +
                "id=" + id +
                ", selectionId=" + selectionId +
                ", milestone='" + milestone + '\'' +
                ", completionPercentage=" + completionPercentage +
                ", isApproved=" + isApproved +
                '}';
    }
}