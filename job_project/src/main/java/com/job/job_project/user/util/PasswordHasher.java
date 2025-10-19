package com.job.job_project.user.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public final class PasswordHasher {
    private PasswordHasher() {}

    public static String sha256WithSaltHex(String plain, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            // concat: plain + HEX(salt) —— 注意：MySQL 的 HEX() 为大写，这里统一转为大写以对齐 SQL
            String hexSalt = bytesToHex(salt).toUpperCase();
            byte[] input = (plain + hexSalt).getBytes(StandardCharsets.UTF_8);
            byte[] hash = md.digest(input);
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public static String sha256Hex(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] input = plain.getBytes(StandardCharsets.UTF_8);
            byte[] hash = md.digest(input);
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public static String bytesToHex(byte[] bytes) {
        if (bytes == null) return "";
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public static byte[] generateSalt(int length) {
        byte[] salt = new byte[length];
        new SecureRandom().nextBytes(salt);
        return salt;
    }
}
