package com.job.job_project.user.dto;

import javax.validation.constraints.NotBlank;

public class LoginRequest {
    @NotBlank
    private String accountNo;
    // 可选：前端可不传，后端自动识别；如账号存在多角色，则需前端指定
    private String role; // student | teacher
    @NotBlank
    private String password;

    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
