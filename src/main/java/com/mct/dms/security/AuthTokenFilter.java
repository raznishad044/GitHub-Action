package com.mct.dms.security;

import java.io.IOException;
import java.util.Date;
import java.util.Optional;


import com.mct.dms.entities.ActiveSession;
import com.mct.dms.repositories.ActiveSessionRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.Cookie;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;

import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.mct.dms.AdminServices.UserDetailsServiceImpl;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Component
public class AuthTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsServiceImpl;

    @Autowired
    private ActiveSessionRepository activeSessionRepository;

    @Value("${session.timeout.minutes}")
    private long sessionTimeOut;

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String requestURI = request.getRequestURI();

        if (requestURI.startsWith("/auth/signin") || requestURI.startsWith("/forgotPassword") || requestURI.equals("/auth/signout")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String jwt = getJwtFromRequest(request);
            logger.debug("Incoming jwt: {}", jwt);

            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                Claims claims = Jwts.parserBuilder()
                        .setSigningKey(jwtUtils.getSecretKey())
                        .build()
                        .parseClaimsJws(jwt)
                        .getBody();

                logger.debug("Decoded JWT claims: {}", claims);

                Optional<ActiveSession> sessionOpt = activeSessionRepository.findByJwtToken(jwt);
                if (sessionOpt.isEmpty()) {
                    logger.warn("Session not found for JWT: {}", jwt);
                    filterChain.doFilter(request, response);
                    return;
                }

                ActiveSession session = sessionOpt.get();
                long currentTime = System.currentTimeMillis();
                long lastActiveTime = session.getLastActivityAt().getTime();
                long sessionTimeoutMillis = sessionTimeOut * 60L * 1000;

                if (currentTime - lastActiveTime > sessionTimeoutMillis) {
                    logger.warn("Session expired for userId: {}, JWT: {}", session.getUser(), jwt);
                    activeSessionRepository.delete(session);

                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("Session expired due to inactivity.");
                    return;
                }

                session.setLastActivityAt(new Date());
                activeSessionRepository.save(session);

                String username = jwtUtils.getUserNameFromJwtToken(jwt);
                UserDetails userDetails = userDetailsServiceImpl.loadUserByUsername(username);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            logger.error("Cannot set user authentication: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

//    @Value("${url.track}")
//    private String trackUrl;
//
//    @Override
//    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
//        return request.getServletPath().equals(trackUrl);
//    }


    /**
     * Extract JWT from Authorization header, cookie, or query parameter.
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        // 1. From Authorization header
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        // 2. From cookie (e.g., HttpOnly or browser-stored)
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if ("token".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        // 3. From query parameter (useful for file downloads, images, etc.)
        String tokenParam = request.getParameter("token");
        if (StringUtils.hasText(tokenParam)) {
            return tokenParam;
        }

        return null;
    }
}



