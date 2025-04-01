//package com.mct.dms.AdminServices.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.authentication.AuthenticationManager;
//import org.springframework.security.config.Customizer;
//import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.crypto.password.LdapShaPasswordEncoder;
//import org.springframework.security.web.SecurityFilterChain;
//
//@EnableWebSecurity
//@Configuration
//public class LdapSecurityConfig {
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        http
//                .authorizeHttpRequests(auth -> auth
//                        .anyRequest().authenticated()
//                )
//                .formLogin(Customizer.withDefaults()) // Use form-based login
//                .logout(Customizer.withDefaults())
//                .httpBasic(Customizer.withDefaults()); // Basic authentication
//
//        return http.build();
//    }
//
//    @Bean
//    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
//        return http.getSharedObject(AuthenticationManagerBuilder.class)
//                .ldapAuthentication()
//                .userDnPatterns("CN={0},CN=Users")
//                .contextSource()
//                .url("ldap://your-ad-server.com:389/dc=yourcompany,dc=com")
//                .managerDn("CN=admin,CN=Users,DC=yourcompany,DC=com")
//                .managerPassword("yourAdminPassword")
//                .and()
//                .passwordCompare()
//                .passwordEncoder(new LdapShaPasswordEncoder())
//                .passwordAttribute("userPassword")
//                .and()`
//                               .build();
//    }
//}
