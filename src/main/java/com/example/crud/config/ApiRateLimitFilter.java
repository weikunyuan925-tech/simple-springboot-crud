
package com.example.crud.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class ApiRateLimitFilter extends OncePerRequestFilter {

    // 用户 API 限流配置
    @Value("${app.rate-limit.max-requests:60}")
    private int maxRequests;

    @Value("${app.rate-limit.window-ms:60000}")
    private long windowMillis;

    // 登录、注册限流配置
    @Value("${app.rate-limit.auth.max-requests:10}")
    private int authMaxRequests;

    @Value("${app.rate-limit.auth.window-ms:60000}")
    private long authWindowMillis;

    // 不同接口、不同 IP 分别计数
    private final ConcurrentHashMap<String, Window> requestCounts =
            new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String contextPath = request.getContextPath();
        String path = request.getRequestURI().substring(contextPath.length());
        String method = request.getMethod();

        String limitKey;
        int requestLimit;
        long requestWindow;

        // 登录接口：只限制 POST 请求
        if ("POST".equalsIgnoreCase(method)
                && "/api/auth/login".equals(path)) {

            limitKey = "login:";
            requestLimit = authMaxRequests;
            requestWindow = authWindowMillis;

            // 注册接口：只限制 POST 请求
        } else if ("POST".equalsIgnoreCase(method)
                && "/api/auth/register".equals(path)) {

            limitKey = "register:";
            requestLimit = authMaxRequests;
            requestWindow = authWindowMillis;

            // 用户 API：保留原有限流范围
        } else if (path.equals("/api/users")
                || path.startsWith("/api/users/")) {

            // 健康检查接口不限制
            if ("/api/users/health".equals(path)) {
                filterChain.doFilter(request, response);
                return;
            }

            limitKey = "users:";
            requestLimit = maxRequests;
            requestWindow = windowMillis;

        } else {
            filterChain.doFilter(request, response);
            return;
        }

        // 不信任客户端传入的 X-Forwarded-For
        String clientIp = request.getRemoteAddr();

        // 登录、注册、用户 API 使用不同计数键
        String counterKey = limitKey + clientIp;

        long now = System.currentTimeMillis();

        AtomicInteger remaining = new AtomicInteger();
        AtomicInteger retryAfter = new AtomicInteger();
        boolean[] allowed = {false};

        requestCounts.compute(counterKey, (key, window) -> {

            // 创建新窗口或重置过期窗口
            if (window == null
                    || now - window.startTime >= requestWindow) {

                remaining.set(requestLimit - 1);
                allowed[0] = true;

                return new Window(
                        now,
                        new AtomicInteger(1),
                        requestWindow
                );
            }

            int count = window.count.incrementAndGet();

            if (count <= requestLimit) {
                remaining.set(requestLimit - count);
                allowed[0] = true;
            } else {
                long seconds = (
                        window.startTime
                                + requestWindow
                                - now
                                + 999
                ) / 1000;

                retryAfter.set((int) Math.max(1, seconds));
                remaining.set(0);
            }

            return window;
        });

        // 清理过期记录，避免 IP 记录无限增长
        if (requestCounts.size() > 10000) {
            requestCounts.entrySet().removeIf(entry ->
                    now - entry.getValue().startTime
                            >= entry.getValue().windowMillis
            );
        }

        response.setHeader(
                "X-RateLimit-Limit",
                String.valueOf(requestLimit)
        );

        response.setHeader(
                "X-RateLimit-Remaining",
                String.valueOf(remaining.get())
        );

        if (!allowed[0]) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json;charset=UTF-8");

            response.setHeader(
                    "Retry-After",
                    String.valueOf(retryAfter.get())
            );

            response.getWriter().write(
                    "{\"status\":429,"
                            + "\"error\":\"Too Many Requests\","
                            + "\"message\":\"请求过于频繁，请稍后重试\"}"
            );

            return;
        }

        filterChain.doFilter(request, response);
    }

    private static class Window {

        private final long startTime;

        private final AtomicInteger count;

        private final long windowMillis;

        private Window(
                long startTime,
                AtomicInteger count,
                long windowMillis
        ) {
            this.startTime = startTime;
            this.count = count;
            this.windowMillis = windowMillis;
        }
    }
}
