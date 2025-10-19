package com.job.job_project.jobs.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 智联招聘职位实体
 */
@Data
@TableName("zhilian_jobs")
public class ZhilianJob {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private LocalDateTime timestamp;
    
    private String sourceUrl;
    
    private String platform;
    
    private String jobTitle;
    
    private String city;
    
    private String district;
    
    private String street;
    
    private String experience;
    
    private String education;
    
    private String companyName;
    
    private String companyType;
    
    private String companySize;
    
    private String industry;
    
    private String salary;
    
    private String raw;
    
    private String fingerprint;
    
    private LocalDateTime firstSeen;
    
    private LocalDateTime lastSeen;
}
