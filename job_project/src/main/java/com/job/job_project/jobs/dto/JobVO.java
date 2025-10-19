package com.job.job_project.jobs.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 统一的职位信息返回对象
 */
@Data
public class JobVO {
    
    /**
     * 职位ID（格式：platform_id，如 boss_123）
     */
    private String id;
    
    /**
     * 平台：boss/zhilian/job51
     */
    private String platform;
    
    /**
     * 职位名称
     */
    private String jobTitle;
    
    /**
     * 公司名称
     */
    private String companyName;
    
    /**
     * 城市
     */
    private String city;
    
    /**
     * 区域（智联和51job有）
     */
    private String district;
    
    /**
     * 薪资
     */
    private String salary;
    
    /**
     * 工作经验
     */
    private String experience;
    
    /**
     * 学历要求
     */
    private String education;
    
    /**
     * 职位链接
     */
    private String jobLink;
    
    /**
     * 公司类型
     */
    private String companyType;
    
    /**
     * 公司规模
     */
    private String companySize;
    
    /**
     * 行业
     */
    private String industry;
    
    /**
     * 发布时间
     */
    private LocalDateTime publishTime;
    
    /**
     * 最后更新时间
     */
    private LocalDateTime lastSeen;
}
