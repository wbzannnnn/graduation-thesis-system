package com.thesis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * 毕业论文选题系统 - Spring Boot 启动类
 * 
 * @author Thesis System
 * @version 1.0
 */
@SpringBootApplication
@EnableConfigurationProperties
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
        
        // 启动成功提示信息
        System.out.println("\n========================================");
        System.out.println("✅ 毕业论文选题系统后端启动成功！");
        System.out.println("========================================");
        System.out.println("🌐 服务地址: http://localhost:8080");
        System.out.println("📚 API 路径: http://localhost:8080/api");
        System.out.println("💾 数据库: SQL Server (ThesisSystem)");
        System.out.println("========================================\n");
    }
}