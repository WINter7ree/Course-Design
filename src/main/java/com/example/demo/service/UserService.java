package com.example.demo.service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.util.CryptoUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // 用户注册
    @Transactional
    public User registerUser(String username, String password) throws Exception {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("用户名已存在");
        }

        // 生成密钥对
        KeyPair keyPair = CryptoUtils.generateKeyPair();
        PublicKey publicKey = keyPair.getPublic();
        PrivateKey privateKey = keyPair.getPrivate();

        // 使用口令加密私钥
        String encryptedPrivateKey = CryptoUtils.encryptPrivateKey(privateKey, password);

        // Base64编码公钥
        String encodedPublicKey = Base64.getEncoder().encodeToString(publicKey.getEncoded());

        // 创建用户
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(CryptoUtils.hashPassword(password));
        user.setPublicKey(encodedPublicKey);
        user.setEncryptedPrivateKey(encryptedPrivateKey);

        return userRepository.save(user);
    }

    // 用户登录
    public User loginUser(String username, String password) throws Exception {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        if (!CryptoUtils.verifyPassword(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("密码错误");
        }

        return user;
    }

    // 修改口令
    @Transactional
    public User changePassword(Long userId, String oldPassword, String newPassword) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        if (!CryptoUtils.verifyPassword(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("旧密码错误");
        }

        // 使用旧口令解密私钥
        PrivateKey privateKey = CryptoUtils.decryptPrivateKey(user.getEncryptedPrivateKey(), oldPassword);

        // 使用新口令重新加密私钥
        String newEncryptedPrivateKey = CryptoUtils.encryptPrivateKey(privateKey, newPassword);

        // 更新用户信息
        user.setPasswordHash(CryptoUtils.hashPassword(newPassword));
        user.setEncryptedPrivateKey(newEncryptedPrivateKey);

        return userRepository.save(user);
    }

    // 获取用户私钥（用于签名）
    public PrivateKey getUserPrivateKey(Long userId, String password) throws Exception {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));

        if (!CryptoUtils.verifyPassword(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("密码错误");
        }

        return CryptoUtils.decryptPrivateKey(user.getEncryptedPrivateKey(), password);
    }
}
