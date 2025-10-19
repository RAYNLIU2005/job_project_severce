package com.job.job_project.jobs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.job.job_project.jobs.entity.ZhilianJob;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 智联招聘职位Mapper
 */
@Mapper
public interface ZhilianJobMapper extends BaseMapper<ZhilianJob> {
    
    /**
     * 统计城市分布
     */
    @Select("SELECT city, COUNT(*) as count FROM zhilian_jobs WHERE city IS NOT NULL GROUP BY city ORDER BY count DESC LIMIT 20")
    List<Map<String, Object>> countByCity();
    
    /**
     * 统计今日新增
     */
    @Select("SELECT COUNT(*) FROM zhilian_jobs WHERE DATE(timestamp) = CURDATE()")
    Long countToday();
    
    /**
     * 统计本周新增
     */
    @Select("SELECT COUNT(*) FROM zhilian_jobs WHERE YEARWEEK(timestamp, 1) = YEARWEEK(CURDATE(), 1)")
    Long countThisWeek();
    
    /**
     * 统计本月新增
     */
    @Select("SELECT COUNT(*) FROM zhilian_jobs WHERE DATE_FORMAT(timestamp, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m')")
    Long countThisMonth();
    
    /**
     * 统计热门职位
     */
    @Select("SELECT job_title, COUNT(*) as count FROM zhilian_jobs GROUP BY job_title ORDER BY count DESC LIMIT 10")
    List<Map<String, Object>> topJobs();
    
    /**
     * 统计热门公司
     */
    @Select("SELECT company_name, COUNT(*) as count FROM zhilian_jobs GROUP BY company_name ORDER BY count DESC LIMIT 10")
    List<Map<String, Object>> topCompanies();
}
