package com.example.demo.controller;

import com.example.demo.entity.OperationLog;
import com.example.demo.entity.User;
import com.example.demo.service.LogService;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private LogService logService;

    // 添加API信息接口
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getApiInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("application", "基于密码技术的用户管理系统");
        info.put("status", "运行中");
        info.put("timestamp", System.currentTimeMillis());
        info.put("endpoints", Arrays.asList(
                "POST /api/register - 用户注册",
                "POST /api/login - 用户登录",
                "POST /api/users/{userId}/change-password - 修改密码",
                "POST /api/users/{userId}/logs - 记录操作日志",
                "GET /api/logs/{logId}/verify - 验证日志签名",
                "GET /api/users/{userId}/logs - 获取用户日志",
                "GET /api/logs - 获取所有日志"
        ));
        return ResponseEntity.ok(info);
    }

    // 用户注册
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerUser(
            @RequestParam String username,
            @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userService.registerUser(username, password);
            response.put("success", true);
            response.put("message", "用户注册成功");
            response.put("userId", user.getId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 用户登录
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginUser(
            @RequestParam String username,
            @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userService.loginUser(username, password);
            response.put("success", true);
            response.put("message", "登录成功");
            response.put("user", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 修改口令
    @PostMapping("/users/{userId}/change-password")
    public ResponseEntity<Map<String, Object>> changePassword(
            @PathVariable Long userId,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userService.changePassword(userId, oldPassword, newPassword);
            response.put("success", true);
            response.put("message", "密码修改成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 记录操作日志
    @PostMapping("/users/{userId}/logs")
    public ResponseEntity<Map<String, Object>> logOperation(
            @PathVariable Long userId,
            @RequestParam String operation,
            @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();
        try {
            OperationLog log = logService.logOperation(userId, operation, password);
            response.put("success", true);
            response.put("message", "操作日志记录成功");
            response.put("log", log);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 验证日志签名
    @GetMapping("/logs/{logId}/verify")
    public ResponseEntity<Map<String, Object>> verifyLogSignature(@PathVariable Long logId) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean isValid = logService.verifyLogSignature(logId);
            response.put("success", true);
            response.put("valid", isValid);
            response.put("message", isValid ? "日志签名验证成功" : "日志签名验证失败，可能被篡改");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // 获取用户日志列表
    @GetMapping("/users/{userId}/logs")
    public ResponseEntity<List<OperationLog>> getUserLogs(@PathVariable Long userId) {
        List<OperationLog> logs = logService.getUserLogs(userId);
        return ResponseEntity.ok(logs);
    }

    // 获取所有日志（管理员功能）
    @GetMapping("/logs")
    public ResponseEntity<List<OperationLog>> getAllLogs() {
        List<OperationLog> logs = logService.getAllLogs();
        return ResponseEntity.ok(logs);
    }
}