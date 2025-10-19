package com.job.job_project.user.controller;

import com.job.job_project.common.exception.BizException;
import com.job.job_project.common.exception.ErrorCode;
import com.job.job_project.common.vo.ApiResponse;
import com.job.job_project.user.dto.ProfileResp;
import com.job.job_project.user.dto.UpdateProfileRequest;
import com.job.job_project.user.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {
    
    private final ProfileService profileService;
    
    /**
     * 获取当前用户的个人信息
     */
    @GetMapping("/me")
    public ApiResponse<ProfileResp> getMyProfile(HttpSession session) {
        Long userId = getUserId(session);
        String role = getRole(session);
        ProfileResp profile = profileService.getProfile(userId, role);
        return ApiResponse.ok(profile);
    }
    
    /**
     * 更新个人信息
     */
    @PutMapping("/me")
    public ApiResponse<?> updateMyProfile(
            @Validated @RequestBody UpdateProfileRequest request,
            HttpSession session) {
        Long userId = getUserId(session);
        String role = getRole(session);
        profileService.updateProfile(userId, role, request);
        return ApiResponse.ok("个人信息已更新");
    }
    
    /**
     * 上传头像
     */
    @PostMapping("/avatar")
    public ApiResponse<String> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            HttpSession session) {
        Long userId = getUserId(session);
        String role = getRole(session);
        String avatarUrl = profileService.uploadAvatar(userId, role, file);
        return ApiResponse.ok("头像上传成功", avatarUrl);
    }
    
    // 辅助方法：从session获取userId
    private Long getUserId(HttpSession session) {
        Object uid = session.getAttribute("uid");
        if (uid == null) {
            throw BizException.of(ErrorCode.UNAUTHORIZED, "未登录");
        }
        if (uid instanceof Long) {
            return (Long) uid;
        }
        try {
            return Long.valueOf(uid.toString());
        } catch (Exception e) {
            throw BizException.of(ErrorCode.UNAUTHORIZED, "用户ID格式错误");
        }
    }
    
    // 辅助方法：从session获取role
    private String getRole(HttpSession session) {
        Object role = session.getAttribute("role");
        if (role == null) {
            throw BizException.of(ErrorCode.UNAUTHORIZED, "未登录");
        }
        return String.valueOf(role);
    }
}
