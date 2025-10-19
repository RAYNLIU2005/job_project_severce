package com.job.job_project.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.job.job_project.user.entity.UserAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface UserAccountMapper extends BaseMapper<UserAccount> {

    @Select("SELECT * FROM users WHERE account_no = #{accountNo} AND role = #{role} LIMIT 1")
    UserAccount findByAccountAndRole(@Param("accountNo") String accountNo,
                                     @Param("role") String role);

    @Select("SELECT * FROM users WHERE account_no = #{accountNo} LIMIT 2")
    List<UserAccount> findByAccount(@Param("accountNo") String accountNo);
}
