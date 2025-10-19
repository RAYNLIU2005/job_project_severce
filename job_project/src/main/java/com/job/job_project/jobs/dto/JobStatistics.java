package com.job.job_project.jobs.dto;

import lombok.Data;

import java.util.Map;

/**
 * 职位统计数据
 */
@Data
public class JobStatistics {
    
    /**
     * 总职位数
     */
    private Long totalJobs;
    
    /**
     * Boss直聘职位数
     */
    private Long bossJobs;
    
    /**
     * 智联招聘职位数
     */
    private Long zhilianJobs;
    
    /**
     * 51Job职位数
     */
    private Long job51Jobs;
    
    /**
     * 今日新增
     */
    private Long todayNew;
    
    /**
     * 本周新增
     */
    private Long weekNew;
    
    /**
     * 本月新增
     */
    private Long monthNew;
    
    /**
     * 城市分布 {城市: 数量}
     */
    private Map<String, Long> cityDistribution;
    
    /**
     * 薪资分布 {薪资区间: 数量}
     */
    private Map<String, Long> salaryDistribution;
    
    /**
     * 学历分布 {学历: 数量}
     */
    private Map<String, Long> educationDistribution;
    
    /**
     * 经验分布 {经验: 数量}
     */
    private Map<String, Long> experienceDistribution;
    
    /**
     * 热门职位Top10
     */
    private Map<String, Long> topJobs;
    
    /**
     * 热门公司Top10
     */
    private Map<String, Long> topCompanies;
}
