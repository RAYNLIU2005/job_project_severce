package com.job.job_project.jobs.dto;

import lombok.Data;

/**
 * 职位搜索请求
 */
@Data
public class JobSearchRequest {
    
    /**
     * 平台：boss/zhilian/job51/all
     */
    private String platform = "all";
    
    /**
     * 搜索关键词（职位名称或公司名称）
     */
    private String keyword;
    
    /**
     * 城市
     */
    private String city;
    
    /**
     * 最低薪资（单位：K）
     */
    private Integer salaryMin;
    
    /**
     * 最高薪资（单位：K）
     */
    private Integer salaryMax;
    
    /**
     * 学历要求
     */
    private String education;
    
    /**
     * 工作经验
     */
    private String experience;
    
    /**
     * 页码（从1开始）
     */
    private Integer page = 1;
    
    /**
     * 每页条数
     */
    private Integer size = 20;
    
    /**
     * 排序字段：timestamp/salary
     */
    private String sortBy = "timestamp";
    
    /**
     * 排序方向：asc/desc
     */
    private String sortOrder = "desc";
    
    /**
     * 时间范围：3days/7days/30days/90days/all
     * 默认最近3天
     */
    private String timeRange = "3days";
}
