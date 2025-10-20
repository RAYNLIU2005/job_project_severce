package com.job.job_project.config;

import com.job.job_project.user.security.LoginInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {
    
    private final LoginInterceptor loginInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/api/**")  // 拦截所有API请求
                .excludePathPatterns(
                        "/api/auth/login",           // 登录接口
                        "/api/auth/logout",          // 登出接口（允许未登录访问）
                        "/api/auth/forgot-password/**",  // 忘记密码相关接口
                        "/api/files/**"              // 静态文件（如有需要）
                );
    }
}
