package com.travel.auth.utils;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 密码加密工具类
 * 使用 SHA-256 + 随机盐
 */
public class PasswordUtils {

    private static final int SALT_LENGTH = 16;
    private static final String ALGORITHM = "SHA-256";

    /**
     * 加密密码
     * @param password 明文密码
     * @return 加密后的密码 (Salt$Hash)
     */
    public static String encrypt(String password) {
        if (password == null) {
            return null;
        }
        try {
            byte[] salt = new byte[SALT_LENGTH];
            SecureRandom random = new SecureRandom();
            random.nextBytes(salt);
            
            byte[] hash = hash(password, salt);
            
            return Base64.getEncoder().encodeToString(salt) + "$" + 
                   Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Password encryption failed", e);
        }
    }

    /**
     * 验证密码
     * @param password 明文密码
     * @param encodedPassword 数据库中存储的加密密码
     * @return 是否匹配
     */
    public static boolean match(String password, String encodedPassword) {
        if (password == null || encodedPassword == null) {
            return false;
        }
        try {
            String[] parts = encodedPassword.split("\\$");
            if (parts.length != 2) {
                // 如果不是 Salt$Hash 格式，可能是旧数据的明文密码，尝试直接比对
                return password.equals(encodedPassword);
            }
            
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[1]);
            
            byte[] actualHash = hash(password, salt);
            
            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] hash(String password, byte[] salt) throws Exception {
        MessageDigest md = MessageDigest.getInstance(ALGORITHM);
        md.update(salt);
        return md.digest(password.getBytes("UTF-8"));
    }
}
