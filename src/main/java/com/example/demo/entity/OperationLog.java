package com.example.demo.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import javax.persistence.*;
import java.text.SimpleDateFormat;
import java.util.Date;

@Entity
@Table(name = "operation_logs")
@Data
public class OperationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String operation;

    @Column(nullable = false)
    private Long timestamp;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String signature;

    // 获取格式化时间（供前端使用）
    public String getFormattedTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new Date(timestamp));
    }

    // 获取用户名（供前端使用）
    public String getUsername() {
        return user != null ? user.getUsername() : "未知用户";
    }

    // 用于签名的日志数据
    @JsonIgnore
    public String getLogData() {
        return user.getId() + "|" + timestamp + "|" + operation;
    }
}