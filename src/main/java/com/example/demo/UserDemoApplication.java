package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UserDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserDemoApplication.class, args);
        System.out.println("=== 基于密码技术的用户管理系统启动成功 ===");
        System.out.println("服务器地址: http://localhost:8080");
        System.out.println("API文档:");
        System.out.println("POST /api/register - 用户注册");
        System.out.println("POST /api/login - 用户登录");
        System.out.println("POST /api/users/{userId}/change-password - 修改密码");
        System.out.println("POST /api/users/{userId}/logs - 记录操作日志");
        System.out.println("GET /api/logs/{logId}/verify - 验证日志签名");
    }
}