package com.job.job_project.user.security;

import com.job.job_project.common.exception.BizException;
import com.job.job_project.common.exception.ErrorCode;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@Aspect
@Component
public class AdminOnlyAspect {

    private final HttpServletRequest request;

    public AdminOnlyAspect(HttpServletRequest request) {
        this.request = request;
    }

    @Around("@annotation(com.job.job_project.user.security.AdminOnly) || @within(com.job.job_project.user.security.AdminOnly)")
    public Object checkAdmin(ProceedingJoinPoint pjp) throws Throwable {
        HttpSession session = request.getSession(false);
        boolean isAdmin = false;
        if (session != null) {
            Object flag = session.getAttribute("isAdmin");
            isAdmin = (flag instanceof Boolean) ? (Boolean) flag : false;
        }
        if (!isAdmin) {
            throw BizException.of(ErrorCode.FORBIDDEN, "管理员权限不足");
        }
        return pjp.proceed();
    }
}
