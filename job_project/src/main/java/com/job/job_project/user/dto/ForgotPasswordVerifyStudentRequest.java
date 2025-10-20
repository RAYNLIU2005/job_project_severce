package com.job.job_project.user.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 忘记密码 - 验证学生信息请求
 */
@Data
public class ForgotPasswordVerifyStudentRequest {
    
    @NotBlank(message = "学号不能为空")
    private String studentId;
    
    @NotBlank(message = "姓名不能为空")
    private String name;
}
