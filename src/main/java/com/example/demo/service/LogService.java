package com.example.demo.service;

import com.example.demo.entity.OperationLog;
import com.example.demo.entity.User;
import com.example.demo.repository.OperationLogRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.util.CryptoUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.List;

@Service
public class LogService {

    @Autowired
    private OperationLogRepository logRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    // 记录操作日志并签名
    @Transactional
    public OperationLog logOperation(Long userId, String operation, String password) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        // 获取用户私钥
        PrivateKey privateKey = userService.getUserPrivateKey(userId, password);

        // 创建日志条目
        OperationLog log = new OperationLog();
        log.setUser(user);
        log.setOperation(operation);
        log.setTimestamp(System.currentTimeMillis());

        // 生成签名
        String signature = CryptoUtils.signData(log.getLogData(), privateKey);
        log.setSignature(signature);

        return logRepository.save(log);
    }

    // 验证日志签名
    public boolean verifyLogSignature(Long logId) throws Exception {
        OperationLog log = logRepository.findById(logId)
                .orElseThrow(() -> new IllegalArgumentException("日志不存在"));

        User user = log.getUser();
        PublicKey publicKey = CryptoUtils.getPublicKeyFromString(user.getPublicKey());

        return CryptoUtils.verifySignature(log.getLogData(), log.getSignature(), publicKey);
    }

    // 获取用户的所有日志
    public List<OperationLog> getUserLogs(Long userId) {
        return logRepository.findByUserId(userId);
    }

    // 获取所有日志
    public List<OperationLog> getAllLogs() {
        return logRepository.findAll();
    }
}
