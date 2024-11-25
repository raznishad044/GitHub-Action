package com.mct.dms.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import com.mct.dms.AdminServices.UserDetailsImpl;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Encoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class JwtUtils {



    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

//    @Value("${bezkoder.app.jwtSecret}")
//    private String jwtSecret;

    private SecretKey secretKey;

    @Value("${bezkoder.app.jwtExpirationMs}")
    private int jwtExpirationMs;

    @Value("${bezkoder.app.jwtCookieName}")
    private String jwtCookie;


    @PostConstruct
    public void init() {
        // Generate a secure key for the HS512 algorithm
        this.secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS512);

        // Log the generated Base64-encoded key (for reference, you should store this securely)
        String base64EncodedSecretKey = Encoders.BASE64.encode(secretKey.getEncoded());
        logger.info("Generated Base64 Secret Key: {}", base64EncodedSecretKey);

        // In a real application, you would save this key in a secure location
        // and inject it from application.properties or an environment variable.
    }

    // Retrieve JWT from cookies
    public String getJwtFromCookies(HttpServletRequest request) {
        Cookie cookie = WebUtils.getCookie(request, jwtCookie);
        return (cookie != null) ? cookie.getValue() : null;
    }

    // Generate JWT Cookie for user
    public ResponseCookie generateJwtCookie(UserDetailsImpl userPrincipal) {
        String jwt = generateTokenFromUsername(userPrincipal.getUsername());
        return ResponseCookie.from(jwtCookie, jwt)
                .path("/")
                .maxAge(24 * 60 * 60) // 1 day
                .httpOnly(true)
              // .secure(false)
              // .sameSite("None")
                .build();
    }

    // Clean JWT Cookie
    public ResponseCookie getCleanJwtCookie() {
        return ResponseCookie.from(jwtCookie, null)
                .path("/")
                .httpOnly(true)                 // Mark the cookie as HttpOnly
            // .secure(false)                   // Mark the cookie as Secure (only send over HTTPS)
              // .sameSite("None")             // Prevent cross-site request usage
                .maxAge(0)
                .build();
    }

    // Get username from JWT Token
    public String getUserNameFromJwtToken(String token) {
        return Jwts.parserBuilder().setSigningKey(secretKey).build()
                .parseClaimsJws(token).getBody().getSubject();
    }

    // Validate JWT Token
    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parserBuilder().setSigningKey(secretKey).build().parse(authToken);
            return true;
        } catch (MalformedJwtException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            logger.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            logger.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.error("JWT claims string is empty: {}", e.getMessage());
        }

        return false;
    }

    // Generate Token from username
    public String generateTokenFromUsername(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs))
                .signWith(secretKey, SignatureAlgorithm.HS512)
                .compact();
    }


// Optionally, add a method to generate a JWT with additional claims, if needed

//    public String generateTokenWithClaims(String username, Map<String, Object> claims) {
//        return Jwts.builder()
//                .setClaims(claims)
//                .setSubject(username)
//                .setIssuedAt(new Date())
//                .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs))
//                .signWith(secretKey, SignatureAlgorithm.HS512)
//                .compact();
//    }

//    @PostConstruct
//    public void init() {
//        // Generate a secure key for the HS512 algorithm
//        this.secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS512);
//
//        // Log the generated Base64-encoded key (for reference, you should store this securely)
//        String base64EncodedSecretKey = Encoders.BASE64.encode(secretKey.getEncoded());
//        logger.info("Generated Base64 Secret Key: {}", base64EncodedSecretKey);
//
//        // In a real application, you would save this key in a secure location
//        // and inject it from application.properties or an environment variable.
//    }
//
//    // Retrieve JWT from cookies
//    public String getJwtFromCookies(HttpServletRequest request) {
//        Cookie cookie = WebUtils.getCookie(request, jwtCookie);
//        return (cookie != null) ? cookie.getValue() : null;
//    }
//
//    // Generate JWT Cookie for user
//    public ResponseCookie generateJwtCookie(UserDetailsImpl userPrincipal) {
//        String jwt = generateTokenFromUsername(userPrincipal.getUsername());
//        return ResponseCookie.from(jwtCookie, jwt).path("/auth").maxAge(24 * 60 * 60).httpOnly(true).build();
//    }
//
//    // Clean JWT Cookie
//    public ResponseCookie getCleanJwtCookie() {
//        return ResponseCookie.from(jwtCookie, null).path("/auth").build();
//    }
//
//    // Get username from JWT Token
//    public String getUserNameFromJwtToken(String token) {
//        return Jwts.parserBuilder().setSigningKey(secretKey).build()
//                .parseClaimsJws(token).getBody().getSubject();
//    }
//
//    // Validate JWT Token
//    public boolean validateJwtToken(String authToken) {
//        try {
//            Jwts.parserBuilder().setSigningKey(secretKey).build().parse(authToken);
//            return true;
//        } catch (MalformedJwtException e) {
//            logger.error("Invalid JWT token: {}", e.getMessage());
//        } catch (ExpiredJwtException e) {
//            logger.error("JWT token is expired: {}", e.getMessage());
//        } catch (UnsupportedJwtException e) {
//            logger.error("JWT token is unsupported: {}", e.getMessage());
//        } catch (IllegalArgumentException e) {
//            logger.error("JWT claims string is empty: {}", e.getMessage());
//        }
//
//        return false;
//    }
//
//    // Generate Token from username
//    public String generateTokenFromUsername(String username) {
//        return Jwts.builder()
//                .setSubject(username)
//                .setIssuedAt(new Date())
//                .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs))
//                .signWith(secretKey, SignatureAlgorithm.HS512)
//                .compact();
//    }
}
