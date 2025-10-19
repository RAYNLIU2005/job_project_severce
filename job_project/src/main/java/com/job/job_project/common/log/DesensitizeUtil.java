package com.job.job_project.common.log;

import java.util.regex.Pattern;

/**
 * 简单脱敏工具：用于日志打印时隐藏密码、验证码、手机号等敏感信息。
 * 注意：仅用于日志，不影响业务入参。
 */
public final class DesensitizeUtil {

    private DesensitizeUtil() {}

    // 简单规则示例：password/verifyCode/adminVerifyCode 字段值用 **** 替换
    private static final Pattern PASSWORD_KV = Pattern.compile("\"(password|currentPassword|newPassword|verifyCode|adminVerifyCode)\"\\s*:\\s*\".*?\"");

    // 手机号简单处理：中间四位隐藏
    private static final Pattern PHONE = Pattern.compile("(1[3-9]\\d{1})(\\d{4})(\\d{4})");

    public static String maskJson(String json) {
        if (json == null || json.isEmpty()) return json;
        String masked = PASSWORD_KV.matcher(json).replaceAll("\"$1\": \"****\"");
        masked = PHONE.matcher(masked).replaceAll("$1****$3");
        return masked;
    }

    public static String maskPlain(String text) {
        if (text == null || text.isEmpty()) return text;
        String masked = text.replaceAll("(?i)password=([^&\\s]+)", "password=****");
        masked = masked.replaceAll("(?i)verifyCode=([^&\\s]+)", "verifyCode=****");
        masked = masked.replaceAll("(?i)adminVerifyCode=([^&\\s]+)", "adminVerifyCode=****");
        return masked;
    }
}
