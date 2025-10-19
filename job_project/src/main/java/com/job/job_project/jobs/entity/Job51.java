package com.job.job_project.jobs.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 51Job职位实体
 */
@Data
@TableName("job51_jobs")
public class Job51 {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private LocalDateTime timestamp;
    
    private String sourceUrl;
    
    private String platform;
    
    private String jobTitle;
    
    private String salary;
    
    private String city;
    
    private String district;
    
    private String experience;
    
    private String education;
    
    private String publishTime;
    
    private String companyName;
    
    private String industry;
    
    private String companyType;
    
    private String companySize;
    
    private String raw;
    
    private String fingerprint;
    
    private LocalDateTime firstSeen;
    
    private LocalDateTime lastSeen;
}
