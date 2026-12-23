package com.thesis.Entity;


import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "system_logs")
public class SystemLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "username", length = 50)
    private String username;

    @Column(name = "action", nullable = false, length = 100)
    private String action;

    @Column(name = "module", length = 50)
    private String module;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Column(name = "user_agent", length = 500)
    private String userAgent;

    @Column(name = "status", length = 20)
    private String status = "SUCCESS";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // 构造函数
    public SystemLog() {
        this.createdAt = LocalDateTime.now();
    }

    // 带参数的构造函数
    public SystemLog(Integer userId, String username, String action, String module, String description) {
        this.userId = userId;
        this.username = username;
        this.action = action;
        this.module = module;
        this.description = description;
        this.createdAt = LocalDateTime.now();
    }

    // Getter和Setter
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // 业务方法
    public void setSuccess() {
        this.status = "SUCCESS";
    }

    public void setFailure() {
        this.status = "FAILURE";
    }

    public void setWarning() {
        this.status = "WARNING";
    }

    public boolean isSuccess() {
        return "SUCCESS".equals(status);
    }

    public boolean isFailure() {
        return "FAILURE".equals(status);
    }

    public boolean isWarning() {
        return "WARNING".equals(status);
    }

    public String getLogLevel() {
        if ("FAILURE".equals(status)) {
            return "ERROR";
        } else if ("WARNING".equals(status)) {
            return "WARN";
        } else {
            return "INFO";
        }
    }

    @Override
    public String toString() {
        return "SystemLog{" +
                "id=" + id +
                ", userId=" + userId +
                ", action='" + action + '\'' +
                ", module='" + module + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
