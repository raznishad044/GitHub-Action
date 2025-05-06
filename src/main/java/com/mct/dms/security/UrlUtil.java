package com.mct.dms.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

public class UrlUtil {

    public static String getDynamicBaseUrl() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            String origin = request.getHeader("Origin");
            return origin != null ? origin : "http://localhost:3000"; // default
        }
        return "http://localhost:3000"; // fallback
    }

}
