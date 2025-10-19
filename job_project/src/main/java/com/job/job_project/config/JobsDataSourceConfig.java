package com.job.job_project.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import javax.sql.DataSource;

/**
 * 就业数据库（第二数据源）配置
 */
@Configuration
@MapperScan(basePackages = "com.job.job_project.jobs.mapper", sqlSessionTemplateRef = "jobsSqlSessionTemplate")
public class JobsDataSourceConfig {

    @Bean(name = "jobsDataSource")
    @ConfigurationProperties(prefix = "jobs.datasource")
    public HikariDataSource jobsDataSource() {
        return new HikariDataSource();
    }

    @Bean(name = "jobsSqlSessionFactory")
    public SqlSessionFactory jobsSqlSessionFactory(@Qualifier("jobsDataSource") DataSource dataSource) throws Exception {
        MybatisSqlSessionFactoryBean bean = new MybatisSqlSessionFactoryBean();
        bean.setDataSource(dataSource);
        bean.setMapperLocations(new PathMatchingResourcePatternResolver()
                .getResources("classpath*:mapper/jobs/**/*.xml"));
        
        // 添加分页插件
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        paginationInterceptor.setMaxLimit(500L);
        interceptor.addInnerInterceptor(paginationInterceptor);
        bean.setPlugins(interceptor);
        
        // MyBatis-Plus 配置
        com.baomidou.mybatisplus.core.MybatisConfiguration configuration = 
            new com.baomidou.mybatisplus.core.MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        bean.setConfiguration(configuration);
        
        return bean.getObject();
    }

    @Bean(name = "jobsSqlSessionTemplate")
    public SqlSessionTemplate jobsSqlSessionTemplate(
            @Qualifier("jobsSqlSessionFactory") SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }
}
