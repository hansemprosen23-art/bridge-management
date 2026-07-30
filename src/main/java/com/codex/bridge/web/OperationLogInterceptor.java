package com.codex.bridge.web;

import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class OperationLogInterceptor implements HandlerInterceptor {
    private final JdbcTemplate jdbc;

    public OperationLogInterceptor(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        if ("GET".equalsIgnoreCase(request.getMethod())) return;
        Object userObject = request.getSession().getAttribute("user");
        if (!(userObject instanceof Map)) return;
        try {
            Map<?, ?> user = (Map<?, ?>) userObject;
            jdbc.update(
                "INSERT INTO operation_logs (user_id, operation_type, operation_content, created_at) VALUES (?, ?, ?, GETDATE())",
                user.get("id"), request.getMethod(), request.getRequestURI()
            );
        } catch (Exception ignored) {
            // Logging must not interrupt the user's business operation.
        }
    }
}
