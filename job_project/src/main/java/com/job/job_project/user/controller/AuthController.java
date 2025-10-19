package com.job.job_project.user.controller;

import com.job.job_project.user.dto.LoginRequest;
import com.job.job_project.user.dto.LoginResp;
import com.job.job_project.user.dto.ChangePasswordRequest;
import com.job.job_project.user.dto.AdminResetPasswordRequest;
import com.job.job_project.user.dto.AuthMeResp;
import com.job.job_project.user.service.AuthService;
import com.job.job_project.common.vo.ApiResponse;
import com.job.job_project.common.exception.BizException;
import com.job.job_project.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<?> login(@Validated @RequestBody LoginRequest req, HttpSession session) {
        LoginResp resp = authService.login(req.getAccountNo(), req.getRole(), req.getPassword());
        // 为保持兼容，仍然保存 uid（此处需要用户ID，当前 LoginResp 不含，可按需补充；此处仅保存角色/权限）
        session.setAttribute("uid", resp.getUserId());
        session.setAttribute("accountNo", resp.getAccountNo());
        session.setAttribute("role", resp.getRole());
        session.setAttribute("isAdmin", resp.isAdmin());
        session.setAttribute("permissions", resp.getPermissions());
        return ApiResponse.ok(resp);
    }

    @PostMapping("/logout")
    public ApiResponse<?> logout(HttpSession session) {
        session.invalidate();
        return ApiResponse.ok("已退出", null);
    }

    @GetMapping("/session")
    public ApiResponse<?> sessionInfo(HttpSession session) {
        Object role = session.getAttribute("role");
        if (role == null) {
            throw BizException.of(ErrorCode.UNAUTHORIZED, "未登录");
        }
        Object uid = session.getAttribute("uid");
        Object isAdmin = session.getAttribute("isAdmin");
        Object permissions = session.getAttribute("permissions");
        AuthMeResp resp = new AuthMeResp();
        if (uid instanceof Long) {
            resp.setUserId((Long) uid);
        } else if (uid != null) {
            try { resp.setUserId(Long.valueOf(uid.toString())); } catch (Exception ignore) {}
        }
        resp.setRole(String.valueOf(role));
        resp.setAdmin(Boolean.TRUE.equals(isAdmin));
        //noinspection unchecked
        resp.setPermissions((List<String>) permissions);
        return ApiResponse.ok(resp);
    }

    @PostMapping("/change-password")
    public ApiResponse<?> changePassword(@Validated @RequestBody ChangePasswordRequest req) {
        authService.changePassword(req);
        return ApiResponse.ok("密码已修改");
    }

    @PostMapping("/admin/reset-password")
    @com.job.job_project.user.security.AdminOnly
    public ApiResponse<?> adminResetPassword(@Validated @RequestBody AdminResetPasswordRequest req) {
        // 校验管理员账号后六位
        javax.servlet.http.HttpSession s = session();
        if (s == null) {
            throw BizException.of(ErrorCode.UNAUTHORIZED, "未登录");
        }
        Object adminAccountNo = s.getAttribute("accountNo");
        if (adminAccountNo == null) {
            throw BizException.of(ErrorCode.UNAUTHORIZED, "未登录");
        }
        String acc = String.valueOf(adminAccountNo);
        String last6 = acc.length() >= 6 ? acc.substring(acc.length() - 6) : acc;
        if (!last6.equals(req.getAdminVerifyCode())) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "管理员校验码错误");
        }
        authService.adminResetPassword(req.getTargetAccountNo(), req.getTargetRole(), req.getNewPassword());
        return ApiResponse.ok("密码已重置");
    }

    // 提供一个安全的方式获取当前线程的 session（用于上面的便捷调用）
    private javax.servlet.http.HttpSession session() {
        return org.springframework.web.context.request.RequestContextHolder.currentRequestAttributes() instanceof org.springframework.web.context.request.ServletRequestAttributes
                ? ((org.springframework.web.context.request.ServletRequestAttributes) org.springframework.web.context.request.RequestContextHolder.currentRequestAttributes()).getRequest().getSession(false)
                : null;
    }
}
