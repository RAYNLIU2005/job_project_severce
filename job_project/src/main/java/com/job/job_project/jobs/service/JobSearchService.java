package com.job.job_project.jobs.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.job.job_project.jobs.dto.JobSearchRequest;
import com.job.job_project.jobs.dto.JobStatistics;
import com.job.job_project.jobs.dto.JobVO;

/**
 * 职位搜索服务接口
 */
public interface JobSearchService {
    
    /**
     * 分页搜索职位
     * @param request 搜索请求
     * @return 分页结果
     */
    Page<JobVO> searchJobs(JobSearchRequest request);
    
    /**
     * 获取职位详情
     * @param platform 平台：boss/zhilian/job51
     * @param id 职位ID
     * @return 职位详情
     */
    JobVO getJobDetail(String platform, Long id);
    
    /**
     * 获取统计数据
     * @return 统计数据
     */
    JobStatistics getStatistics();
    
    /**
     * 获取指定平台的统计数据
     * @param platform 平台
     * @return 统计数据
     */
    JobStatistics getStatisticsByPlatform(String platform);
}
