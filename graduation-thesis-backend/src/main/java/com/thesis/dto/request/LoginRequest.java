package com.thesis.dto.request;

public class LoginRequest {
    private String username;
    private String password;
    private String role;

    // 必须有无参构造函数
    public LoginRequest() {
    }

    // getter和setter
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}