package com.thesis.dto.request;

public class NotificationCreateRequest { private Integer userId;
    private String title;
    private String content;
    private String type; // SYSTEM, APPLICATION, PROGRESS, etc.
    private String relatedType; // 关联类型
    private Integer relatedId;  // 关联ID

    // Getters and Setters
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getRelatedType() { return relatedType; }
    public void setRelatedType(String relatedType) { this.relatedType = relatedType; }

    public Integer getRelatedId() { return relatedId; }
    public void setRelatedId(Integer relatedId) { this.relatedId = relatedId; }
}
