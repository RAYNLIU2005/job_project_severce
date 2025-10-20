package com.job.job_project.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 忘记密码 - 验证联系方式请求
 */
@Data
public class ForgotPasswordVerifyIdCardRequest {
    
    @NotBlank(message = "学号不能为空")
    private String studentId;
    
    @NotBlank(message = "验证方式不能为空")
    @Pattern(regexp = "^(phone|email)$", message = "验证方式只能是phone或email")
    private String verifyMethod;
    
    /**
     * 手机号（当verifyMethod=phone时必填）
     */
    private String phone;
    
    /**
     * 邮箱（当verifyMethod=email时必填）
     */
    private String email;
}
