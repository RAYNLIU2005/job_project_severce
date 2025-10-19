package com.job.job_project.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.job.job_project.user.entity.Teacher;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TeacherMapper extends BaseMapper<Teacher> {

    @Select("SELECT * FROM teachers WHERE user_id = #{userId} LIMIT 1")
    Teacher findByUserId(@Param("userId") Long userId);
}
