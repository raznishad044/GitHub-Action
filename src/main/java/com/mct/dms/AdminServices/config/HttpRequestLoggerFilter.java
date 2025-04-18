package com.mct.dms.AdminServices.config;

import jakarta.servlet.*;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class HttpRequestLoggerFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(HttpRequestLoggerFilter.class);

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization (optional, if needed)
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // Get the start time for logging processing time
        long startTime = System.currentTimeMillis();

        // Cast the request to HttpServletRequest to access HTTP-specific details
        HttpServletRequest httpRequest = (HttpServletRequest) request;

        // Log the incoming request details (e.g., method, URI)
        logger.info("Incoming Request: {} {} - {}", httpRequest.getMethod(), httpRequest.getRequestURI(), httpRequest.getRemoteAddr());

        // Pass the request and response to the next filter or servlet in the chain
        chain.doFilter(request, response);

        // Calculate the processing time
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        // Log the processing time
        logger.info("Request processed in {} ms: {} {}", duration, httpRequest.getMethod(), httpRequest.getRequestURI());
    }

    @Override
    public void destroy() {
        // Cleanup (optional, if needed)
    }
}
