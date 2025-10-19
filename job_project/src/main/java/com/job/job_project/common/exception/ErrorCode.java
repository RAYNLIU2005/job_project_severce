package com.job.job_project.common.exception;

public enum ErrorCode {
    // 2xx 成功
    OK(0, "OK"),

    // 4xx 客户端错误
    INVALID_PARAM(400, "参数错误"),
    UNAUTHORIZED(401, "未认证或凭证无效"),
    FORBIDDEN(403, "无权限或账号被禁用"),
    NOT_FOUND(404, "资源不存在"),
    LOCKED(423, "账号被锁定"),

    // 5xx 服务端错误
    INTERNAL_ERROR(500, "服务器内部错误");

    private final int code;
    private final String defaultMessage;

    ErrorCode(int code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public int code() { return code; }
    public String defaultMessage() { return defaultMessage; }
}
