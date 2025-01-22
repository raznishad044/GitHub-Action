package com.mct.dms.AdminServices.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import com.mct.dms.AdminServices.UserDetailsServiceImpl;
import com.mct.dms.security.AuthEntryPointJwt;
import com.mct.dms.security.AuthTokenFilter;

@EnableWebSecurity
@Configuration
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Autowired
    private AuthTokenFilter authTokenFilter;

    @Autowired
    private AuthEntryPointJwt authEntryPointJwt;

    @Autowired
    private UserDetailsServiceImpl userDetailsServiceImpl;

    // Password encoder
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // AuthenticationManager bean
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.setAllowedOrigins(List.of("http://192.168.100.167:3000", "http://localhost:3000")); // Specific frontend origin
        corsConfiguration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        corsConfiguration.setAllowedHeaders(List.of("*"));
        corsConfiguration.setAllowCredentials(true); // Allow credentials (cookies, authorization headers)

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);
        return new CorsFilter(source);
    }

    // AuthenticationProvider bean
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        daoAuthenticationProvider.setUserDetailsService(userDetailsServiceImpl); // Inject UserDetailsServiceImpl
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder()); // Inject password encoder
        return daoAuthenticationProvider;
    }

    // SecurityFilterChain bean
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {

        // Disable CSRF, configure authorized requests, exception handling, and session management
        httpSecurity
                .csrf(csrf -> csrf.disable())
                .cors()
                .and()
                .authorizeHttpRequests(auth -> auth
<<<<<<< 7cafdb6645c0f62ef64110f6a2268c76a5a95b33
                .requestMatchers("/auth/**", "/forgotPassword/**", "/api/**", "/extractor/**", "/h2-console/**", "/users/set-password", "/department/**", "/document/**", "/users/**", "/controller/**", "/documents/**", "/reset/**", "/tesseract/**", "/form/**", "/folder/**", "/profile/**", "/permission/**","/workflow/**").permitAll()
                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/translate/**", "/swagger-ui/index.html").permitAll()
                .requestMatchers("/details/**").permitAll()
                .requestMatchers("/editor/**", "/converter/**", "/track/**",
                        "/fileUploadApi/**", "download/**", "/fileEditor/**", "/indexApi/**", "/uploadFiles/**", "/permission/**").authenticated()
                .anyRequest().authenticated()
=======
                        .requestMatchers( "/auth/**", "/forgotPassword/**", "/api/**","/extractor/**","/h2-console/**","/users/set-password","/department/**","/document/**","/users/**","/controller/**","/documents/**","/reset/**","/tesseract/**","/form/**").permitAll()
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html","/translate/**", "/swagger-ui/index.html").permitAll()
                        .requestMatchers("/details/**").permitAll()
                        .requestMatchers("/","/editor/**", "/fileEditor/**","/fileUploadApi/**", "/indexApi/**").permitAll()// Document Editor API's
                        .requestMatchers("/openEditor.html/**").permitAll() // Hard cocde for testing 
                       
                        .requestMatchers(  "/converter/**", "/track/**",
                                "download/**","/uploadFiles/**","/permission/**").authenticated()
                        .anyRequest().authenticated()
>>>>>>> 618e08716f5cb227a31a42e7499da0287d753094
                )
                .exceptionHandling(ex -> ex.authenticationEntryPoint(authEntryPointJwt))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // Allow the H2 console to be embedded in an iframe by setting frameOptions to sameOrigin
        httpSecurity.headers(headers -> headers.frameOptions().sameOrigin());

        // Add JWT Token filter before UsernamePasswordAuthenticationFilter
        httpSecurity.addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class);
        httpSecurity.authenticationProvider(authenticationProvider());

        return httpSecurity.build();
    }
}
