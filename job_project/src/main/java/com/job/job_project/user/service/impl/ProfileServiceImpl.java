package com.job.job_project.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.job.job_project.common.exception.BizException;
import com.job.job_project.common.exception.ErrorCode;
import com.job.job_project.user.dto.ProfileResp;
import com.job.job_project.user.dto.UpdateProfileRequest;
import com.job.job_project.user.entity.Student;
import com.job.job_project.user.entity.Teacher;
import com.job.job_project.user.entity.UserAccount;
import com.job.job_project.user.mapper.StudentMapper;
import com.job.job_project.user.mapper.TeacherMapper;
import com.job.job_project.user.mapper.UserAccountMapper;
import com.job.job_project.user.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {
    
    private final UserAccountMapper userAccountMapper;
    private final StudentMapper studentMapper;
    private final TeacherMapper teacherMapper;
    
    @Value("${file.upload.avatar-dir:avatar}")
    private String avatarDir;
    
    @Override
    public ProfileResp getProfile(Long userId, String role) {
        UserAccount user = userAccountMapper.selectById(userId);
        if (user == null) {
            throw BizException.of(ErrorCode.NOT_FOUND, "用户不存在");
        }
        
        ProfileResp resp = new ProfileResp();
        resp.setUserId(userId);
        resp.setAccountNo(user.getAccountNo());
        resp.setRole(role);
        
        if ("student".equals(role)) {
            Student student = studentMapper.selectById(userId);
            if (student != null) {
                resp.setName(student.getName());
                resp.setDepartment(student.getDepartment());
                resp.setMobile(student.getMobile());
                resp.setEmail(student.getEmail());
                resp.setAvatar(student.getAvatar());
                resp.setMajor(student.getMajor());
                resp.setClassName(student.getClassName());
            }
        } else if ("teacher".equals(role)) {
            Teacher teacher = teacherMapper.selectById(userId);
            if (teacher != null) {
                resp.setName(teacher.getName());
                resp.setDepartment(teacher.getDepartment());
                resp.setMobile(teacher.getMobile());
                resp.setEmail(teacher.getEmail());
                resp.setAvatar(teacher.getAvatar());
                resp.setIsAdmin(teacher.getIsSuperAdmin() == 1);
            }
        }
        
        return resp;
    }
    
    @Override
    public void updateProfile(Long userId, String role, UpdateProfileRequest request) {
        if ("student".equals(role)) {
            // 学生只能修改手机号和邮箱
            LambdaUpdateWrapper<Student> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(Student::getUserId, userId);
            
            // 学生权限：仅允许修改手机和邮箱
            if (request.getMobile() != null) {
                wrapper.set(Student::getMobile, request.getMobile());
            }
            if (request.getEmail() != null) {
                wrapper.set(Student::getEmail, request.getEmail());
            }
            
            studentMapper.update(null, wrapper);
        } else if ("teacher".equals(role)) {
            // 检查是否是管理员
            Teacher teacher = teacherMapper.selectById(userId);
            if (teacher == null) {
                throw BizException.of(ErrorCode.NOT_FOUND, "教师信息不存在");
            }
            
            boolean isAdmin = teacher.getIsSuperAdmin() == 1;
            
            LambdaUpdateWrapper<Teacher> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(Teacher::getUserId, userId);
            
            if (isAdmin) {
                // 管理员可以修改全部
                if (request.getName() != null) {
                    wrapper.set(Teacher::getName, request.getName());
                }
                if (request.getMobile() != null) {
                    wrapper.set(Teacher::getMobile, request.getMobile());
                }
                if (request.getEmail() != null) {
                    wrapper.set(Teacher::getEmail, request.getEmail());
                }
            } else {
                // 普通教师只能修改手机和邮箱
                if (request.getMobile() != null) {
                    wrapper.set(Teacher::getMobile, request.getMobile());
                }
                if (request.getEmail() != null) {
                    wrapper.set(Teacher::getEmail, request.getEmail());
                }
            }
            
            teacherMapper.update(null, wrapper);
        }
    }
    
    @Override
    public String uploadAvatar(Long userId, String role, MultipartFile file) {
        if (file.isEmpty()) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "文件为空");
        }
        
        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "只能上传图片文件");
        }
        
        // 检查文件大小（限制为2MB）
        if (file.getSize() > 2 * 1024 * 1024) {
            throw BizException.of(ErrorCode.INVALID_PARAM, "图片大小不能超过2MB");
        }
        
        try {
            // 确保目录存在
            Path uploadPath = Paths.get(avatarDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = userId + "_" + System.currentTimeMillis() + extension;
            
            // 保存文件
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath);
            
            // 更新数据库
            String avatarUrl = "/avatar/" + filename;
            if ("student".equals(role)) {
                LambdaUpdateWrapper<Student> wrapper = new LambdaUpdateWrapper<>();
                wrapper.eq(Student::getUserId, userId);
                wrapper.set(Student::getAvatar, avatarUrl);
                studentMapper.update(null, wrapper);
            } else if ("teacher".equals(role)) {
                LambdaUpdateWrapper<Teacher> wrapper = new LambdaUpdateWrapper<>();
                wrapper.eq(Teacher::getUserId, userId);
                wrapper.set(Teacher::getAvatar, avatarUrl);
                teacherMapper.update(null, wrapper);
            }
            
            return avatarUrl;
        } catch (IOException e) {
            throw BizException.of(ErrorCode.INTERNAL_ERROR, "文件上传失败：" + e.getMessage());
        }
    }
}
