//package com.mct.dms.configuration;
//
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.thymeleaf.spring6.SpringTemplateEngine;
//import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
//import org.thymeleaf.templatemode.TemplateMode;
//
//import java.util.HashSet;
//import java.util.Set;
//
//@Configuration
//public class ThymeleafConfig {
//
//
//    @Bean
//    public SpringTemplateEngine templateEngine() {
//        SpringTemplateEngine templateEngine = new SpringTemplateEngine();
//        templateEngine.setTemplateResolver(templateResolver());
//
//        // Create a custom evaluation context
//        DefaultThymeleafEvaluationContext evaluationContext = new DefaultThymeleafEvaluationContext();
//
//        // Configure security settings
//        Set<String> allowedMethodPatterns = new HashSet<>();
//        allowedMethodPatterns.add("java.io.File#getName");
//
//        evaluationContext.setMethodAccessor(new WhitelistMethodAccessor(allowedMethodPatterns));
//
//        templateEngine.setEngineContextFactory(context -> evaluationContext);
//
//        return templateEngine;
//    }
//
//    @Bean
//    public SpringResourceTemplateResolver templateResolver() {
//        SpringResourceTemplateResolver templateResolver = new SpringResourceTemplateResolver();
//        templateResolver.setPrefix("classpath:/templates/");
//        templateResolver.setSuffix(".html");
//        templateResolver.setTemplateMode(TemplateMode.HTML);
//        return templateResolver;
//    }
//
//
//}
