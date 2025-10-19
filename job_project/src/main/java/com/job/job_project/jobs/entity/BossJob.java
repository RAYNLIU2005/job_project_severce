package com.job.job_project.jobs.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Boss直聘职位实体
 */
@Data
@TableName("boss_jobs")
public class BossJob {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private LocalDateTime timestamp;
    
    private String sourceUrl;
    
    private String platform;
    
    private String jobTitle;
    
    private String companyName;
    
    private String experience;
    
    private String education;
    
    private String city;
    
    private String salary;
    
    private String jobLink;
    
    private String raw;
    
    private String fingerprint;
    
    private LocalDateTime firstSeen;
    
    private LocalDateTime lastSeen;
}
