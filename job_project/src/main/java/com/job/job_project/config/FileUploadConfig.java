package com.job.job_project.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;
import java.nio.file.Paths;

@Configuration
public class FileUploadConfig implements WebMvcConfigurer {
    
    @Value("${file.upload.avatar-dir:avatar}")
    private String avatarDir;
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 构建项目内部的绝对路径
        String absolutePath;
        File avatarFile = new File(avatarDir);
        
        if (avatarFile.isAbsolute()) {
            // 如果配置的是绝对路径，直接使用
            absolutePath = avatarDir;
        } else {
            // 如果是相对路径，相对于项目根目录
            String projectRoot = System.getProperty("user.dir");
            absolutePath = Paths.get(projectRoot, avatarDir).toString();
        }
        
        // 配置头像访问路径
        registry.addResourceHandler("/avatar/**")
                .addResourceLocations("file:" + absolutePath + File.separator);
        
        System.out.println("头像存储路径配置为: " + absolutePath);
    }
}
