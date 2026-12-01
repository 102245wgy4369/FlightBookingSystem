package com.example.util;

import java.security.MessageDigest;

public class SecurityUtil {
    
    // SHA-256 加密方法
    public static String sha256(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            
            // 将字节数组转换成 16 进制字符串
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
            
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }

    //  123456 加密后的样
    public static void main(String[] args) {
        System.out.println(sha256("123456"));
        // 输出应为: 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92
    }
}