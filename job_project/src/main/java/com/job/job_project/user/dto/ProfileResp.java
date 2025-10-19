package com.job.job_project.user.dto;

import lombok.Data;

@Data
public class ProfileResp {
    private Long userId;
    private String accountNo;
    private String role; // student / teacher
    private String name;
    private String department;
    private String mobile;
    private String email;
    private String avatar;
    
    // 学生特有字段
    private String major;
    private String className;
    
    // 教师特有字段
    private Boolean isAdmin;
}
