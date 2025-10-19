package com.job.job_project.common.exception;

public class BizException extends RuntimeException {
    private final ErrorCode code;
    private final String detailMessage;

    public BizException(ErrorCode code) {
        super(code.defaultMessage());
        this.code = code;
        this.detailMessage = null;
    }

    public BizException(ErrorCode code, String message) {
        super(message == null || message.isEmpty() ? code.defaultMessage() : message);
        this.code = code;
        this.detailMessage = message;
    }

    public ErrorCode getErrorCode() {
        return code;
    }

    public int getCode() { return code.code(); }

    public String getDetailMessage() {
        return detailMessage == null || detailMessage.isEmpty() ? code.defaultMessage() : detailMessage;
    }

    public static BizException of(ErrorCode code) { return new BizException(code); }
    public static BizException of(ErrorCode code, String message) { return new BizException(code, message); }
}
