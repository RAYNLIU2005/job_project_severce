package com.job.job_project.config;

import com.job.job_project.common.vo.ApiResponse;
import com.job.job_project.common.exception.BizException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    public ResponseEntity<ApiResponse<?>> handleBiz(BizException e) {
        int code = e.getCode();
        HttpStatus status;
        switch (code) {
            case 401: status = HttpStatus.UNAUTHORIZED; break;
            case 403: status = HttpStatus.FORBIDDEN; break;
            case 404: status = HttpStatus.NOT_FOUND; break;
            case 423: status = HttpStatus.LOCKED; break;
            case 400: status = HttpStatus.BAD_REQUEST; break;
            default: status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return new ResponseEntity<>(ApiResponse.error(code, e.getDetailMessage()), status);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldError() != null ?
                e.getBindingResult().getFieldError().getDefaultMessage() : "参数校验失败";
        return new ResponseEntity<>(ApiResponse.error(400, msg), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResponse<?>> handleBind(BindException e) {
        String msg = e.getBindingResult().getFieldError() != null ?
                e.getBindingResult().getFieldError().getDefaultMessage() : "参数绑定失败";
        return new ResponseEntity<>(ApiResponse.error(400, msg), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<?>> handleNotReadable(HttpMessageNotReadableException e) {
        return new ResponseEntity<>(ApiResponse.error(400, "请求体解析失败"), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<?>> handleIllegalArg(IllegalArgumentException e) {
        return new ResponseEntity<>(ApiResponse.error(400, e.getMessage()), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<?>> handleRuntime(RuntimeException e) {
        return new ResponseEntity<>(ApiResponse.error(500, e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
