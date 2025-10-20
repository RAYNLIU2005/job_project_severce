package com.job.job_project.user.service;

import com.job.job_project.user.dto.LoginResp;
import com.job.job_project.user.dto.ChangePasswordRequest;
import com.job.job_project.common.vo.ApiResponse;

public interface AuthService {

    /**
     * 登录
     * @param accountNo 账号（学号/工号）
     * @param role 角色（student/teacher）
     * @param password 明文密码
     * @return 已通过校验的用户
     */
    LoginResp login(String accountNo, String role, String password);

    /**
     * 用户自助修改密码
     */
    void changePassword(ChangePasswordRequest req);

    /**
     * 管理员重置指定用户密码
     */
    void adminResetPassword(String targetAccountNo, String targetRole, String newPassword);

    /**
     * 忘记密码 - 验证学生信息
     */
    void verifyStudentInfo(String studentId, String name);

    /**
     * 忘记密码 - 验证手机号
     */
    void verifyPhone(String studentId, String phone);

    /**
     * 忘记密码 - 验证邮箱
     */
    void verifyEmail(String studentId, String email);

    /**
     * 忘记密码 - 重置密码
     */
    void resetPasswordByForgot(String studentId, String newPassword);
}

