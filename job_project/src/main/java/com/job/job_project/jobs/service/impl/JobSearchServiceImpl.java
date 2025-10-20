package com.job.job_project.jobs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.job.job_project.jobs.dto.JobSearchRequest;
import com.job.job_project.jobs.dto.JobStatistics;
import com.job.job_project.jobs.dto.JobVO;
import com.job.job_project.jobs.entity.BossJob;
import com.job.job_project.jobs.entity.Job51;
import com.job.job_project.jobs.entity.ZhilianJob;
import com.job.job_project.jobs.mapper.BossJobMapper;
import com.job.job_project.jobs.mapper.Job51Mapper;
import com.job.job_project.jobs.mapper.ZhilianJobMapper;
import com.job.job_project.jobs.service.JobSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 职位搜索服务实现
 */
@Service
@RequiredArgsConstructor
public class JobSearchServiceImpl implements JobSearchService {

    private final BossJobMapper bossJobMapper;
    private final ZhilianJobMapper zhilianJobMapper;
    private final Job51Mapper job51Mapper;

    @Override
    public Page<JobVO> searchJobs(JobSearchRequest request) {
        // 限制最大数据量：前端最多显示10页，每页20条，后端最多返回230条
        final int MAX_RECORDS = 230;
        final int MAX_PAGE = (int) Math.ceil((double) MAX_RECORDS / request.getSize()); // 12页
        
        // 如果请求的页码超过最大页数，返回空结果
        if (request.getPage() > MAX_PAGE) {
            Page<JobVO> emptyPage = new Page<>(request.getPage(), request.getSize(), 0);
            emptyPage.setRecords(new ArrayList<>());
            return emptyPage;
        }
        
        String platform = request.getPlatform();
        
        if ("all".equalsIgnoreCase(platform)) {
            // 查询所有平台并合并结果
            return searchAllPlatforms(request);
        } else if ("boss".equalsIgnoreCase(platform)) {
            return searchBossJobs(request);
        } else if ("zhilian".equalsIgnoreCase(platform)) {
            return searchZhilianJobs(request);
        } else if ("job51".equalsIgnoreCase(platform)) {
            return searchJob51Jobs(request);
        } else {
            // 默认查询所有
            return searchAllPlatforms(request);
        }
    }

    /**
     * 搜索Boss直聘职位
     */
    private Page<JobVO> searchBossJobs(JobSearchRequest request) {
        Page<BossJob> page = new Page<>(request.getPage(), request.getSize());
        QueryWrapper<BossJob> wrapper = buildBossQuery(request);
        
        Page<BossJob> resultPage = bossJobMapper.selectPage(page, wrapper);
        
        // 限制最大总数为230
        long limitedTotal = Math.min(resultPage.getTotal(), 230);
        
        // 转换为VO
        Page<JobVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), limitedTotal);
        voPage.setRecords(resultPage.getRecords().stream()
                .map(this::convertBossToVO)
                .collect(Collectors.toList()));
        
        return voPage;
    }

    /**
     * 搜索智联招聘职位
     */
    private Page<JobVO> searchZhilianJobs(JobSearchRequest request) {
        Page<ZhilianJob> page = new Page<>(request.getPage(), request.getSize());
        QueryWrapper<ZhilianJob> wrapper = buildZhilianQuery(request);
        
        Page<ZhilianJob> resultPage = zhilianJobMapper.selectPage(page, wrapper);
        
        // 限制最大总数为230
        long limitedTotal = Math.min(resultPage.getTotal(), 230);
        
        Page<JobVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), limitedTotal);
        voPage.setRecords(resultPage.getRecords().stream()
                .map(this::convertZhilianToVO)
                .collect(Collectors.toList()));
        
        return voPage;
    }

    /**
     * 搜索51Job职位
     */
    private Page<JobVO> searchJob51Jobs(JobSearchRequest request) {
        Page<Job51> page = new Page<>(request.getPage(), request.getSize());
        QueryWrapper<Job51> wrapper = buildJob51Query(request);
        
        Page<Job51> resultPage = job51Mapper.selectPage(page, wrapper);
        
        // 限制最大总数为230
        long limitedTotal = Math.min(resultPage.getTotal(), 230);
        
        Page<JobVO> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), limitedTotal);
        voPage.setRecords(resultPage.getRecords().stream()
                .map(this::convertJob51ToVO)
                .collect(Collectors.toList()));
        
        return voPage;
    }

    /**
     * 搜索所有平台（简化版：只查询一个平台，实际可以合并多个平台结果）
     */
    private Page<JobVO> searchAllPlatforms(JobSearchRequest request) {
        // 简化实现：优先查询Boss直聘
        // 完整实现需要查询三个平台并合并结果
        return searchBossJobs(request);
    }

    /**
     * 构建Boss查询条件
     */
    private QueryWrapper<BossJob> buildBossQuery(JobSearchRequest request) {
        QueryWrapper<BossJob> wrapper = new QueryWrapper<>();
        
        // 关键词搜索
        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.and(w -> w.like("job_title", request.getKeyword())
                    .or().like("company_name", request.getKeyword()));
        }
        
        // 城市筛选
        if (StringUtils.hasText(request.getCity())) {
            wrapper.like("city", request.getCity());
        }
        
        // 学历筛选
        if (StringUtils.hasText(request.getEducation())) {
            wrapper.like("education", request.getEducation());
        }
        
        // 经验筛选
        if (StringUtils.hasText(request.getExperience())) {
            wrapper.like("experience", request.getExperience());
        }
        
        // 时间范围筛选（使用last_seen字段）
        applyTimeRangeFilter(wrapper, request.getTimeRange(), "last_seen");
        
        // 排序
        if ("timestamp".equals(request.getSortBy())) {
            wrapper.orderByDesc("timestamp");
        } else {
            wrapper.orderByDesc("id");
        }
        
        return wrapper;
    }

    /**
     * 构建智联查询条件
     */
    private QueryWrapper<ZhilianJob> buildZhilianQuery(JobSearchRequest request) {
        QueryWrapper<ZhilianJob> wrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.and(w -> w.like("job_title", request.getKeyword())
                    .or().like("company_name", request.getKeyword()));
        }
        
        if (StringUtils.hasText(request.getCity())) {
            wrapper.like("city", request.getCity());
        }
        
        if (StringUtils.hasText(request.getEducation())) {
            wrapper.like("education", request.getEducation());
        }
        
        if (StringUtils.hasText(request.getExperience())) {
            wrapper.like("experience", request.getExperience());
        }
        
        // 时间范围筛选（使用last_seen字段）
        applyTimeRangeFilter(wrapper, request.getTimeRange(), "last_seen");
        
        wrapper.orderByDesc("timestamp");
        
        return wrapper;
    }

    /**
     * 构建51Job查询条件
     */
    private QueryWrapper<Job51> buildJob51Query(JobSearchRequest request) {
        QueryWrapper<Job51> wrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.and(w -> w.like("job_title", request.getKeyword())
                    .or().like("company_name", request.getKeyword()));
        }
        
        if (StringUtils.hasText(request.getCity())) {
            wrapper.like("city", request.getCity());
        }
        
        if (StringUtils.hasText(request.getEducation())) {
            wrapper.like("education", request.getEducation());
        }
        
        if (StringUtils.hasText(request.getExperience())) {
            wrapper.like("experience", request.getExperience());
        }
        
        // 时间范围筛选（使用last_seen字段）
        applyTimeRangeFilter(wrapper, request.getTimeRange(), "last_seen");
        
        wrapper.orderByDesc("timestamp");
        
        return wrapper;
    }

    /**
     * 应用时间范围过滤
     * @param wrapper 查询条件包装器
     * @param timeRange 时间范围：3days/7days/30days/90days/all
     * @param fieldName 时间字段名
     */
    private <T> void applyTimeRangeFilter(QueryWrapper<T> wrapper, String timeRange, String fieldName) {
        if ("all".equalsIgnoreCase(timeRange)) {
            // 查询全部，不添加时间限制
            return;
        }
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = null;
        
        switch (timeRange) {
            case "3days":
                startTime = now.minusDays(3);
                break;
            case "7days":
                startTime = now.minusDays(7);
                break;
            case "30days":
                startTime = now.minusDays(30);
                break;
            case "90days":
                startTime = now.minusDays(90);
                break;
            default:
                // 默认最近3天
                startTime = now.minusDays(3);
                break;
        }
        
        if (startTime != null) {
            wrapper.ge(fieldName, startTime);
        }
    }

    /**
     * Boss职位转VO
     */
    private JobVO convertBossToVO(BossJob job) {
        JobVO vo = new JobVO();
        vo.setId("boss_" + job.getId());
        vo.setPlatform("boss");
        vo.setJobTitle(job.getJobTitle());
        vo.setCompanyName(job.getCompanyName());
        vo.setCity(job.getCity());
        vo.setSalary(job.getSalary());
        vo.setExperience(job.getExperience());
        vo.setEducation(job.getEducation());
        vo.setJobLink(job.getJobLink());
        vo.setPublishTime(job.getTimestamp());
        vo.setLastSeen(job.getLastSeen());
        return vo;
    }

    /**
     * 智联职位转VO
     */
    private JobVO convertZhilianToVO(ZhilianJob job) {
        JobVO vo = new JobVO();
        vo.setId("zhilian_" + job.getId());
        vo.setPlatform("zhilian");
        vo.setJobTitle(job.getJobTitle());
        vo.setCompanyName(job.getCompanyName());
        vo.setCity(job.getCity());
        vo.setDistrict(job.getDistrict());
        vo.setSalary(job.getSalary());
        vo.setExperience(job.getExperience());
        vo.setEducation(job.getEducation());
        vo.setJobLink(job.getSourceUrl()); // 使用sourceUrl作为职位链接
        vo.setCompanyType(job.getCompanyType());
        vo.setCompanySize(job.getCompanySize());
        vo.setIndustry(job.getIndustry());
        vo.setPublishTime(job.getTimestamp());
        vo.setLastSeen(job.getLastSeen());
        return vo;
    }

    /**
     * 51Job职位转VO
     */
    private JobVO convertJob51ToVO(Job51 job) {
        JobVO vo = new JobVO();
        vo.setId("job51_" + job.getId());
        vo.setPlatform("job51");
        vo.setJobTitle(job.getJobTitle());
        vo.setCompanyName(job.getCompanyName());
        vo.setCity(job.getCity());
        vo.setDistrict(job.getDistrict());
        vo.setSalary(job.getSalary());
        vo.setExperience(job.getExperience());
        vo.setEducation(job.getEducation());
        vo.setJobLink(job.getSourceUrl()); // 使用sourceUrl作为职位链接
        vo.setCompanyType(job.getCompanyType());
        vo.setCompanySize(job.getCompanySize());
        vo.setIndustry(job.getIndustry());
        vo.setPublishTime(job.getTimestamp());
        vo.setLastSeen(job.getLastSeen());
        return vo;
    }

    @Override
    public JobVO getJobDetail(String platform, Long id) {
        if ("boss".equalsIgnoreCase(platform)) {
            BossJob job = bossJobMapper.selectById(id);
            return job != null ? convertBossToVO(job) : null;
        } else if ("zhilian".equalsIgnoreCase(platform)) {
            ZhilianJob job = zhilianJobMapper.selectById(id);
            return job != null ? convertZhilianToVO(job) : null;
        } else if ("job51".equalsIgnoreCase(platform)) {
            Job51 job = job51Mapper.selectById(id);
            return job != null ? convertJob51ToVO(job) : null;
        }
        return null;
    }

    @Override
    public JobStatistics getStatistics() {
        JobStatistics stats = new JobStatistics();
        
        // 总数统计
        long bossCount = bossJobMapper.selectCount(null);
        long zhilianCount = zhilianJobMapper.selectCount(null);
        long job51Count = job51Mapper.selectCount(null);
        
        stats.setBossJobs(bossCount);
        stats.setZhilianJobs(zhilianCount);
        stats.setJob51Jobs(job51Count);
        stats.setTotalJobs(bossCount + zhilianCount + job51Count);
        
        // 今日/本周/本月新增
        stats.setTodayNew(
            bossJobMapper.countToday() + 
            zhilianJobMapper.countToday() + 
            job51Mapper.countToday()
        );
        
        stats.setWeekNew(
            bossJobMapper.countThisWeek() + 
            zhilianJobMapper.countThisWeek() + 
            job51Mapper.countThisWeek()
        );
        
        stats.setMonthNew(
            bossJobMapper.countThisMonth() + 
            zhilianJobMapper.countThisMonth() + 
            job51Mapper.countThisMonth()
        );
        
        // 城市分布（合并三个平台）
        Map<String, Long> cityMap = new HashMap<>();
        mergeCityStats(cityMap, bossJobMapper.countByCity());
        mergeCityStats(cityMap, zhilianJobMapper.countByCity());
        mergeCityStats(cityMap, job51Mapper.countByCity());
        stats.setCityDistribution(cityMap);
        
        // 热门职位
        Map<String, Long> topJobsMap = new HashMap<>();
        mergeTopStats(topJobsMap, bossJobMapper.topJobs());
        mergeTopStats(topJobsMap, zhilianJobMapper.topJobs());
        mergeTopStats(topJobsMap, job51Mapper.topJobs());
        stats.setTopJobs(topJobsMap);
        
        // 热门公司
        Map<String, Long> topCompaniesMap = new HashMap<>();
        mergeTopStats(topCompaniesMap, bossJobMapper.topCompanies());
        mergeTopStats(topCompaniesMap, zhilianJobMapper.topCompanies());
        mergeTopStats(topCompaniesMap, job51Mapper.topCompanies());
        stats.setTopCompanies(topCompaniesMap);
        
        return stats;
    }

    @Override
    public JobStatistics getStatisticsByPlatform(String platform) {
        // 简化实现，可扩展
        return getStatistics();
    }

    /**
     * 合并城市统计
     */
    private void mergeCityStats(Map<String, Long> target, List<Map<String, Object>> source) {
        for (Map<String, Object> item : source) {
            String city = (String) item.get("city");
            Long count = ((Number) item.get("count")).longValue();
            target.merge(city, count, Long::sum);
        }
    }

    /**
     * 合并Top统计
     */
    private void mergeTopStats(Map<String, Long> target, List<Map<String, Object>> source) {
        for (Map<String, Object> item : source) {
            // 获取第一个非count字段作为key
            String key = null;
            Long count = null;
            
            for (Map.Entry<String, Object> entry : item.entrySet()) {
                if ("count".equalsIgnoreCase(entry.getKey())) {
                    count = ((Number) entry.getValue()).longValue();
                } else {
                    key = String.valueOf(entry.getValue());
                }
            }
            
            if (key != null && count != null) {
                target.merge(key, count, Long::sum);
            }
        }
    }
}
