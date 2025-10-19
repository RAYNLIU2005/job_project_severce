package com.job.job_project.user.service;

import com.job.job_project.user.dto.ProfileResp;
import com.job.job_project.user.dto.UpdateProfileRequest;
import org.springframework.web.multipart.MultipartFile;

public interface ProfileService {
    /**
     * 获取当前用户的个人信息
     */
    ProfileResp getProfile(Long userId, String role);
    
    /**
     * 更新个人信息
     */
    void updateProfile(Long userId, String role, UpdateProfileRequest request);
    
    /**
     * 上传头像
     */
    String uploadAvatar(Long userId, String role, MultipartFile file);
}
