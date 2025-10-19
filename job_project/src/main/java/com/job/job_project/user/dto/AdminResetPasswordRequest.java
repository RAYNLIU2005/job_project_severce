package com.job.job_project.user.dto;

import javax.validation.constraints.NotBlank;

public class AdminResetPasswordRequest {
    @NotBlank
    private String targetAccountNo;
    private String targetRole; // 可选：student | teacher（多角色需指定）
    @NotBlank
    private String newPassword;
    @NotBlank
    private String adminVerifyCode; // 管理员账号后六位

    public String getTargetAccountNo() { return targetAccountNo; }
    public void setTargetAccountNo(String targetAccountNo) { this.targetAccountNo = targetAccountNo; }
    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    public String getAdminVerifyCode() { return adminVerifyCode; }
    public void setAdminVerifyCode(String adminVerifyCode) { this.adminVerifyCode = adminVerifyCode; }
}
