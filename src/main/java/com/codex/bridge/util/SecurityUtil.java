package com.codex.bridge.util;

import java.util.Map;
import javax.servlet.http.HttpSession;

public final class SecurityUtil {
    private SecurityUtil() {}

    public static boolean isAdmin(HttpSession session) {
        Object value = session.getAttribute("user");
        return value instanceof Map && "admin".equals(((Map<?, ?>) value).get("role"));
    }

    public static boolean isViewer(Object user) {
        return user instanceof Map && "viewer".equals(((Map<?, ?>) user).get("role"));
    }
}
