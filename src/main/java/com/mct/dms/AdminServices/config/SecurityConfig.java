package com.mct.dms.AdminServices.config;

import com.mct.dms.AdminServices.UserDetailsServiceImpl;
import com.mct.dms.security.AuthEntryPointJwt;
import com.mct.dms.security.AuthTokenFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.List;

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

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        List<String> originsList = Arrays.asList(allowedOrigins.split(","));
        corsConfiguration.setAllowedOrigins(originsList);
        corsConfiguration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        corsConfiguration.setAllowedHeaders(List.of("*"));
        corsConfiguration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);
        return new CorsFilter(source);
    }

//    @Bean
//    public CorsFilter corsFilter() {
//        CorsConfiguration corsConfiguration = new CorsConfiguration();
//        corsConfiguration.setAllowedOrigins(List.of("http://192.168.100.167:3000","http://localhost:3000", "http://localhost:3001","http://localhost:8080","https://web-sandbox.oaiusercontent.com"));
//        corsConfiguration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
//        corsConfiguration.setAllowedHeaders(List.of("*"));
//        corsConfiguration.setAllowCredentials(true);
//
//        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//        source.registerCorsConfiguration("/**", corsConfiguration);
//        return new CorsFilter(source);
//    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsServiceImpl);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
//        List<String> publicEndpoints = Arrays.asList(
//                "/auth/**", "/forgotPassword/**",
//                "/users/set-password"
//        );
//
//        List<String> swaggerEndpoints = Arrays.asList(
//                "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/translate/**",
//                "/swagger-ui/index.html"
//        );
//
//
//        List<String> editorEndpoints = Arrays.asList(
//                "/editor.html", "/documents/**", "/web-apps/**", "/error",
//                "/index.html", "/auth/**", "/css/**", "/js/**", "/images/**", "/favicon.ico",
//                "/editor/**", "/scripts/**", "/create/**", "/track/**",
//                "/download", "/convert", "/upload", "/converter",
//                "/csv", "/config", "/downloadhistory", "/delete", "/create", "/assets",
//                "/files", "/saveas", "/rename", "/reference", "/historydata", "/restore",
//               "/downloadFile/**", "/" ,"/history", "/static/**","/create-redirect/**"
//        );
//
//        List<String> thymeleafEndpoints = Arrays.asList(
//                "/templates/**", "/webjars/**", "/css/**", "/js/**", "/images/**",
//                "/*.html", "/*.css", "/*.js", "/*.png", "/*.jpg", "/*.jpeg", "/*.gif", "/*.svg"
//        );
//
//        List<String> metadataEndpoints = Arrays.asList(
//                "/details/**","/EnhancedMetadata/**", "/metadata/**", "/metaSearch/**",
//                "/document/**", "/users/**", "/controller/**",
//                "/documents/**", "/reset/**", "/tesseract/**", "/form/**", "/folder/**", "/profile/**",
//                "/permission/**", "/workflow/**", "/forms/**", "/watermark/**", "/automationWorkflow/**",
//                "/notify/**", "/indexApi/**", "/login.html/**","/invite/**","/view-document","/delivery/**","/print/**",
//                "/document-links/**","/digital-signature/**","/audit/**"
//        );
//
//        List<String> authenticatedEndpoints = Arrays.asList(
//                "/uploadFiles/**", "/permission/**"
//                ,"/document/**", "/users/**", "/controller/**",
//                "/documents/**", "/reset/**", "/tesseract/**", "/form/**", "/folder/**", "/profile/**",
//                "/permission/**", "/workflow/**", "/forms/**", "/watermark/**", "/automationWorkflow/**",
//                "/notify/**", "/indexApi/**", "/login.html/**","/invite/**","/view-document","/delivery/**","/print/**",
//                "/document-links/**","/digital-signature/**","/audit/**",
//                "/auth/**","/delivery/**","/collab/**", "/extractor/**"
//
//        );
//
//        httpSecurity
//                .csrf(csrf -> csrf.disable())
//                .cors()
//                .and()
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers(publicEndpoints.stream()
//                                .map(AntPathRequestMatcher::new)
//                                .toArray(AntPathRequestMatcher[]::new)).permitAll()
//                        .requestMatchers(swaggerEndpoints.stream()
//                                .map(AntPathRequestMatcher::new)
//                                .toArray(AntPathRequestMatcher[]::new)).authenticated()
//                        .requestMatchers(editorEndpoints.stream()
//                                .map(AntPathRequestMatcher::new)
//                                .toArray(AntPathRequestMatcher[]::new)).permitAll()
//                        .requestMatchers(thymeleafEndpoints.stream()
//                                .map(AntPathRequestMatcher::new)
//                                .toArray(AntPathRequestMatcher[]::new)).permitAll()
//                        .requestMatchers(metadataEndpoints.stream()
//                                .map(AntPathRequestMatcher::new)
//                                .toArray(AntPathRequestMatcher[]::new)).authenticated()
//                        .requestMatchers(authenticatedEndpoints.stream()
//                                .map(AntPathRequestMatcher::new)
//                                .toArray(AntPathRequestMatcher[]::new)).authenticated()
//                        .anyRequest().authenticated()
//                )
//                .headers(headers -> headers.frameOptions().sameOrigin())
//                .addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class)
//                .authenticationProvider(authenticationProvider());
//
//        return httpSecurity.build();
//    }


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        List<String> publicEndpoints = Arrays.asList(
                "/auth/**", "/forgotPassword/**",
                "/users/set-password"
        );

        List<String> swaggerEndpoints = Arrays.asList(
                "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/translate/**",
                "/swagger-ui/index.html"
        );

        List<String> editorEndpoints = Arrays.asList(
                "/editor.html", "/documents/**", "/web-apps/**", "/error",
                "/index.html", "/auth/**", "/css/**", "/js/**", "/images/**", "/favicon.ico",
                "/editor/**", "/scripts/**", "/create/**", "/track/**",
                "/download", "/convert", "/upload", "/converter",
                "/csv", "/config", "/downloadhistory", "/delete", "/create", "/assets",
                "/files", "/saveas", "/rename", "/reference", "/historydata", "/restore",
                "/downloadFile/**"
        );

        List<String> thymeleafEndpoints = Arrays.asList(
                "/templates/**", "/webjars/**", "/css/**", "/js/**", "/images/**",
                "/*.html", "/*.css", "/*.js", "/*.png", "/*.jpg", "/*.jpeg", "/*.gif", "/*.svg"
        );

        List<String> metadataEndpoints = Arrays.asList(
                "/details/**","/EnhancedMetadata/**", "/metadata/**", "/metaSearch/**",
                "/document/**", "/users/**", "/controller/**",
                "/documents/**", "/reset/**", "/tesseract/**", "/form/**", "/folder/**", "/profile/**",
                "/permission/**", "/workflow/**", "/forms/**", "/watermark/**", "/automationWorkflow/**",
                "/notify/**", "/indexApi/**", "/login.html/**","/invite/**","/view-document","/delivery/**","/print/**",
                "/document-links/**","/digital-signature/**","/audit/**", "/"
        );

        List<String> authenticatedEndpoints = Arrays.asList(
                "/uploadFiles/**", "/permission/**"
                ,"/document/**", "/users/**", "/controller/**",
                "/documents/**", "/reset/**", "/tesseract/**", "/form/**", "/folder/**", "/profile/**",
                "/permission/**", "/workflow/**", "/forms/**", "/watermark/**", "/automationWorkflow/**",
                "/notify/**", "/indexApi/**", "/login.html/**","/invite/**","/view-document","/delivery/**","/print/**",
                "/document-links/**","/digital-signature/**","/audit/**",
                "/auth/**","/delivery/**","/collab/**", "/extractor/**","/history"

        );

        httpSecurity
                .csrf(csrf -> csrf.disable())
                .cors()
                .and()
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(publicEndpoints.stream()
                                .map(AntPathRequestMatcher::new)
                                .toArray(AntPathRequestMatcher[]::new)).permitAll()
                        .requestMatchers(swaggerEndpoints.stream()
                                .map(AntPathRequestMatcher::new)
                                .toArray(AntPathRequestMatcher[]::new)).authenticated()
                        .requestMatchers(editorEndpoints.stream()
                                .map(AntPathRequestMatcher::new)
                                .toArray(AntPathRequestMatcher[]::new)).permitAll()
                        .requestMatchers(thymeleafEndpoints.stream()
                                .map(AntPathRequestMatcher::new)
                                .toArray(AntPathRequestMatcher[]::new)).authenticated()
                        .requestMatchers(metadataEndpoints.stream()
                                .map(AntPathRequestMatcher::new)
                                .toArray(AntPathRequestMatcher[]::new)).authenticated()
                        .requestMatchers(authenticatedEndpoints.stream()
                                .map(AntPathRequestMatcher::new)
                                .toArray(AntPathRequestMatcher[]::new)).authenticated()
                        .anyRequest().authenticated()
                )
                .headers(headers -> headers.frameOptions().sameOrigin())
                .addFilterBefore(authTokenFilter, UsernamePasswordAuthenticationFilter.class)
                .authenticationProvider(authenticationProvider());

        return httpSecurity.build();
    }
}
