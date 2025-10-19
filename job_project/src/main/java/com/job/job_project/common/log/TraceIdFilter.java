package com.job.job_project.common.log;

import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

/**
 * 为每次请求注入 traceId 到 MDC，并记录基础访问日志（方法、URI、状态码、耗时）。
 * 不修改响应体，确保对现有功能零侵入。
 */
@Component
public class TraceIdFilter extends OncePerRequestFilter {

    private static final String TRACE_ID_KEY = "traceId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        long start = System.currentTimeMillis();
        String traceId = MDC.get(TRACE_ID_KEY);
        boolean putByThisFilter = false;
        if (traceId == null || traceId.isEmpty()) {
            traceId = UUID.randomUUID().toString().replace("-", "");
            MDC.put(TRACE_ID_KEY, traceId);
            putByThisFilter = true;
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            long cost = System.currentTimeMillis() - start;
            String method = request.getMethod();
            String uri = request.getRequestURI();
            int status = response.getStatus();
            // 基础访问日志（INFO）
            org.slf4j.LoggerFactory.getLogger("HTTP").info("{} {} -> status={} cost={}ms", method, uri, status, cost);
            if (putByThisFilter) {
                MDC.remove(TRACE_ID_KEY);
            }
        }
    }
}
