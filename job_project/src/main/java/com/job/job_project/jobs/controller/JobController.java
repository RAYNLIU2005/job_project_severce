package com.job.job_project.jobs.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.job.job_project.common.vo.ApiResponse;
import com.job.job_project.jobs.dto.JobSearchRequest;
import com.job.job_project.jobs.dto.JobStatistics;
import com.job.job_project.jobs.dto.JobVO;
import com.job.job_project.jobs.service.JobSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 职位信息控制器
 */
@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobSearchService jobSearchService;

    /**
     * 搜索职位列表
     */
    @GetMapping("/list")
    public ApiResponse<Page<JobVO>> searchJobs(JobSearchRequest request) {
        Page<JobVO> page = jobSearchService.searchJobs(request);
        return ApiResponse.ok(page);
    }

    /**
     * 获取职位详情
     */
    @GetMapping("/detail/{platform}/{id}")
    public ApiResponse<JobVO> getJobDetail(
            @PathVariable String platform,
            @PathVariable Long id) {
        JobVO jobVO = jobSearchService.getJobDetail(platform, id);
        if (jobVO != null) {
            return ApiResponse.ok(jobVO);
        }
        return ApiResponse.error(404, "职位不存在");
    }

    /**
     * 获取统计数据
     */
    @GetMapping("/statistics")
    public ApiResponse<JobStatistics> getStatistics() {
        JobStatistics statistics = jobSearchService.getStatistics();
        return ApiResponse.ok(statistics);
    }

    /**
     * 获取指定平台的统计数据
     */
    @GetMapping("/statistics/{platform}")
    public ApiResponse<JobStatistics> getStatisticsByPlatform(@PathVariable String platform) {
        JobStatistics statistics = jobSearchService.getStatisticsByPlatform(platform);
        return ApiResponse.ok(statistics);
    }
}
