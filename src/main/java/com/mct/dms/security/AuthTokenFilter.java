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

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenFilter.class);

    @Value("${session.timeout.minutes}")
    private int sessionTimeOut;

    @Autowired
    private ActiveSessionRepository activeSessionRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String requestUri = request.getRequestURI();

        // Skip JWT validation for login API
        if (requestUri.equals("/auth/signin") || requestUri.equals("/auth/signout")) {
            filterChain.doFilter(request, response);
            return;
        }

        String jwt = jwtUtils.getJwtFromCookies(request); // Extract JWT from cookies
        if (jwt == null || !jwtUtils.validateJwtToken(jwt)) {
            logger.warn("Invalid or missing JWT token");
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String username = jwtUtils.getUserNameFromJwtToken(jwt);

            // Fetch active session from the database
            Optional<ActiveSession> sessionOpt = activeSessionRepository.findByJwtToken(jwt);
            if (sessionOpt.isEmpty()) {
                logger.warn("Session not found for JWT: {}", jwt);
                filterChain.doFilter(request, response);  // Let the request continue
                return;
            }

            ActiveSession session = sessionOpt.get();
            long currentTime = System.currentTimeMillis();
            long lastActiveTime = session.getLastActivityAt().getTime();
            long sessionTimeoutMillis = sessionTimeOut * 60L * 1000;

            if (currentTime - lastActiveTime > sessionTimeoutMillis) {
                logger.warn("Session expired for user: {}, JWT: {}", username, jwt);
                activeSessionRepository.delete(session);
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.getWriter().write("Session expired due to inactivity.");
                return;
            }

            // Update session last activity timestamp
            session.setLastActivityAt(new Date());
            activeSessionRepository.save(session);

            // Authenticate user and set SecurityContext
            UserDetails userDetails = userDetailsServiceImpl.loadUserByUsername(username);
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);

        } catch (Exception e) {
            logger.error("Authentication error: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }


    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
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
