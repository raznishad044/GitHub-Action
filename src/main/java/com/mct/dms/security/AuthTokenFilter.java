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

@Component
public class AuthTokenFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsServiceImpl;

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    @Value("${session.timeout.minutes}")
    private int sessionTimeOut;

    @Autowired
    private ActiveSessionRepository activeSessionRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            // Extract JWT from the request
            String jwt = jwtUtils.getJwtFromCookies(request);
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                String username = jwtUtils.getUserNameFromJwtToken(jwt);

                // Fetch session from database
                Optional<ActiveSession> sessionOpt = activeSessionRepository.findByJwtToken(jwt);
                if (sessionOpt.isEmpty()) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("Session expired. Please log in again.");
                    return;
                }

                ActiveSession session = sessionOpt.get();
                long currentTime = System.currentTimeMillis();
                long lastActiveTime = session.getLastActivityAt().getTime();

                long sessionTimeoutMillis = (long) sessionTimeOut * 60 * 1000;

                // Check if session is inactive for more than 60 minutes
                if (currentTime - lastActiveTime > sessionTimeoutMillis) {
                    activeSessionRepository.delete(session);
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("Session expired due to inactivity.");
                    return;
                }

                // Update last active time
                session.setLastActivityAt(new Date());
                activeSessionRepository.save(session);
                // Load user details and set authentication
                UserDetails userDetails = userDetailsServiceImpl.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken authentication
                        = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            logger.error("Cannot set user authentication: {}", e.getMessage());
        }

        // Continue with the filter chain
        filterChain.doFilter(request, response);
    }

//     @Override
//     protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
//         String requestUri=request.getRequestURI();
//         if ( requestUri.startsWith("/")) {
//             filterChain.doFilter(request, response);
//             return;
//         }
//         try {
//             // Parse JWT from Authorization header
// //            String jwt = parseJwt(request);
//             String jwt = jwtUtils.getJwtFromCookies(request);
//             // Debug log for the token being processed
//             logger.debug("Extracted token: {}", jwt);
//             if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
//                 String username = jwtUtils.getUserNameFromJwtToken(jwt);
//                 // Load user details by username
//                 UserDetails userDetails = userDetailsServiceImpl.loadUserByUsername(username);
//                 if (userDetails != null) { // Check if userDetails is not null
//                     // Create Authentication token
//                     UsernamePasswordAuthenticationToken authentication =
//                             new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
//                     authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
//                     // Set Authentication in the SecurityContext
//                     SecurityContextHolder.getContext().setAuthentication(authentication);
//                 } else {
//                     logger.warn("UserDetails not found for username: {}", username);
//                 }
//             } else {
//                 logger.warn("JWT is either null or invalid: {}", jwt);
//             }
//         } catch (Exception e) {
//             logger.error("Cannot set user authentication: {}", e.getMessage());
//         }
//         // Continue with the request
//         filterChain.doFilter(request, response);
//     }
//    private String parseJwt(HttpServletRequest request) {
//        // Get JWT token from the Authorization header
//        String headerAuth = request.getHeader("Authorization");
//
//        if (headerAuth != null && headerAuth.startsWith("Bearer ")) {
//            return headerAuth.substring(7); // Remove "Bearer " prefix
//        }
//
//        return null;
//    }
//    private String parseJwt(HttpServletRequest request) {
//        String jwt = jwtUtils.getJwtFromCookies(request);
//        return jwt;
//    }
}
