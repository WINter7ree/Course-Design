package com.example.demo.util;

import javax.crypto.*;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.KeySpec;
import java.util.Base64;

public class CryptoUtils {

    private static final String KEY_ALGORITHM = "RSA";
    private static final int KEY_SIZE = 2048;
    private static final String SYMMETRIC_ALGORITHM = "AES";
    private static final String PBE_ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int PBE_ITERATIONS = 65536;
    private static final int PBE_KEY_LENGTH = 256;
    private static final String SIGNATURE_ALGORITHM = "SHA256withRSA";

    // 生成RSA密钥对
    public static KeyPair generateKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(KEY_ALGORITHM);
        keyPairGenerator.initialize(KEY_SIZE);
        return keyPairGenerator.generateKeyPair();
    }

    // 使用口令加密私钥
    public static String encryptPrivateKey(PrivateKey privateKey, String password) throws Exception {
        byte[] salt = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);

        SecretKey secretKey = deriveKey(password, salt);

        Cipher cipher = Cipher.getInstance(SYMMETRIC_ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        byte[] encryptedKey = cipher.doFinal(privateKey.getEncoded());

        byte[] combined = new byte[salt.length + encryptedKey.length];
        System.arraycopy(salt, 0, combined, 0, salt.length);
        System.arraycopy(encryptedKey, 0, combined, salt.length, encryptedKey.length);

        return Base64.getEncoder().encodeToString(combined);
    }

    // 使用口令解密私钥
    public static PrivateKey decryptPrivateKey(String encryptedPrivateKey, String password) throws Exception {
        byte[] combined = Base64.getDecoder().decode(encryptedPrivateKey);

        byte[] salt = new byte[16];
        byte[] encryptedKey = new byte[combined.length - salt.length];
        System.arraycopy(combined, 0, salt, 0, salt.length);
        System.arraycopy(combined, salt.length, encryptedKey, 0, encryptedKey.length);

        SecretKey secretKey = deriveKey(password, salt);

        Cipher cipher = Cipher.getInstance(SYMMETRIC_ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        byte[] privateKeyBytes = cipher.doFinal(encryptedKey);

        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        return keyFactory.generatePrivate(new java.security.spec.PKCS8EncodedKeySpec(privateKeyBytes));
    }

    // 从口令派生密钥
    private static SecretKey deriveKey(String password, byte[] salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance(PBE_ALGORITHM);
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, PBE_ITERATIONS, PBE_KEY_LENGTH);
        SecretKey secretKey = factory.generateSecret(spec);
        return new SecretKeySpec(secretKey.getEncoded(), SYMMETRIC_ALGORITHM);
    }

    // 对数据进行签名
    public static String signData(String data, PrivateKey privateKey) throws Exception {
        Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM);
        signature.initSign(privateKey);
        signature.update(data.getBytes(StandardCharsets.UTF_8));
        byte[] digitalSignature = signature.sign();
        return Base64.getEncoder().encodeToString(digitalSignature);
    }

    // 验证签名
    public static boolean verifySignature(String data, String signature, PublicKey publicKey) throws Exception {
        Signature sig = Signature.getInstance(SIGNATURE_ALGORITHM);
        sig.initVerify(publicKey);
        sig.update(data.getBytes(StandardCharsets.UTF_8));
        byte[] signatureBytes = Base64.getDecoder().decode(signature);
        return sig.verify(signatureBytes);
    }

    // 从字符串重建公钥
    public static PublicKey getPublicKeyFromString(String publicKeyString) throws Exception {
        byte[] publicBytes = Base64.getDecoder().decode(publicKeyString);
        KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGORITHM);
        return keyFactory.generatePublic(new java.security.spec.X509EncodedKeySpec(publicBytes));
    }

    // 生成密码哈希（Java 8兼容版本）
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("密码哈希失败", e);
        }
    }

    // 验证密码
    public static boolean verifyPassword(String password, String passwordHash) {
        return hashPassword(password).equals(passwordHash);
    }
}
