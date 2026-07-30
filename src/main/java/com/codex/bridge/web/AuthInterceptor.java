package com.codex.bridge.web;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        if (path.equals("/login") || path.equals("/register") || path.startsWith("/public/") || path.startsWith("/uploads/") || path.startsWith("/error")) {
            return true;
        }
        Object user = request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect("/login");
            return false;
        }
        if (com.codex.bridge.util.SecurityUtil.isViewer(user)) {
            if ("/logout".equals(path) && "POST".equalsIgnoreCase(request.getMethod())) return true;
            if (!isSafeMethod(request.getMethod())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "只读查看者不能修改系统数据。");
                return false;
            }
            String target = readOnlyTarget(path);
            if (target != null) {
                response.sendRedirect(target);
                return false;
            }
        }
        return true;
    }

    private boolean isSafeMethod(String method) {
        return "GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method) || "OPTIONS".equalsIgnoreCase(method);
    }

    private String readOnlyTarget(String path) {
        if (path.matches("/bridges/\\d+/edit")) return path.replaceFirst("/edit$", "");
        if ("/bridges/new".equals(path)) return "/bridges";
        if (path.matches("/basic-cards/bridge/\\d+/edit")) return path.replaceFirst("/edit$", "");
        if (path.matches("/initial-inspections/\\d+/edit")) return path.replaceFirst("/edit$", "");
        if (path.matches("/initial-inspections/bridge/\\d+/new")) return path.replaceFirst("/initial-inspections/bridge/(\\d+)/new", "/bridges/$1");
        if (path.matches("/periodic-inspections/\\d+/edit")) return path.replaceFirst("/edit$", "");
        if (path.matches("/periodic-inspections/bridge/\\d+/(new|latest/edit)")) return path.replaceFirst("/periodic-inspections/bridge/(\\d+)/(new|latest/edit)", "/bridges/$1");
        return null;
    }
}
