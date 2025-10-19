package com.job.job_project.user.dto;

import java.util.List;

public class LoginResp {
    private Long userId;
    private String accountNo;
    private String role;
    private boolean isAdmin;
    private List<String> permissions;
    private boolean needChangePassword;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isAdmin() { return isAdmin; }
    public void setAdmin(boolean admin) { isAdmin = admin; }
    public List<String> getPermissions() { return permissions; }
    public void setPermissions(List<String> permissions) { this.permissions = permissions; }
    public boolean isNeedChangePassword() { return needChangePassword; }
    public void setNeedChangePassword(boolean needChangePassword) { this.needChangePassword = needChangePassword; }
}
