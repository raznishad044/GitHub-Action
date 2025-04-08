package com.mct.dms.security;

import java.io.IOException;
import java.util.Date;
import java.util.Optional;


import com.mct.dms.entities.ActiveSession;
import com.mct.dms.repositories.ActiveSessionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;

import org.springframework.web.filter.OncePerRequestFilter;

import com.mct.dms.AdminServices.UserDetailsServiceImpl;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;



//@Component
//public class AuthTokenFilter extends OncePerRequestFilter {
//
//    @Autowired
//    private JwtUtils jwtUtils;
//
//    @Autowired
//    private UserDetailsServiceImpl userDetailsServiceImpl;
//
//    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//                                    HttpServletResponse response,
//                                    FilterChain filterChain) throws ServletException, IOException {
//
//        String requestURI = request.getRequestURI();
//
//        // Skip JWT for public endpoints
//        if (requestURI.startsWith("/auth/") || requestURI.startsWith("/forgotPassword")) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        try {
//            String jwt = jwtUtils.getJwtFromRequest(request);
//            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
//                String username = jwtUtils.getUserNameFromJwtToken(jwt);
//                UserDetails userDetails = userDetailsServiceImpl.loadUserByUsername(username);
//
//                UsernamePasswordAuthenticationToken authentication =
//                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
//                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//
//                SecurityContextHolder.getContext().setAuthentication(authentication);
//            }
//        } catch (Exception e) {
//            logger.error("Cannot set user authentication: {}", e.getMessage());
//        }
//
//        filterChain.doFilter(request, response);
//    }
//}



@Component
public class AuthTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsServiceImpl;

    @Autowired
    private ActiveSessionRepository activeSessionRepository;

    @Value("${session.timeout.minutes}") // define in application.properties/yml
    private long sessionTimeOut;

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String requestURI = request.getRequestURI();

        if (requestURI.startsWith("/auth/signin") || requestURI.startsWith("/forgotPassword")  || requestURI.equals("/auth/signout")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String jwt = jwtUtils.getJwtFromRequest(request);
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {

                // 🔐 Check Active Session
                Optional<ActiveSession> sessionOpt = activeSessionRepository.findByJwtToken(jwt);
                if (sessionOpt.isEmpty()) {
                    logger.warn("Session not found for JWT: {}", jwt);
                    filterChain.doFilter(request, response);  // let it through if you want public access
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

                // 🔄 Update session activity timestamp
                session.setLastActivityAt(new Date());
                activeSessionRepository.save(session);

                // ✅ Continue setting authentication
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
}

