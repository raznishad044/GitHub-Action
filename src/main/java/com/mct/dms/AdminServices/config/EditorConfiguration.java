package com.mct.dms.AdminServices.config;

import com.mct.dms.documentserver.models.filemodel.EditorConfig;
import com.mct.dms.entities.User;
import com.mct.dms.services.DocumentEditUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;


@Configuration
public class EditorConfiguration {

    @Value("${files.docservice.url.site}")
    private String docserviceSite;

    @Value("${files.docservice.url.api}")
    private String docserviceApiUrl;

    @Value("${files.docservice.languages}")
    private String supportedLanguages;

    @Autowired
    private DocumentEditUserService userService;

    @Bean
    @Scope("prototype")
    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            return userService.findUserByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found: " + email));
        }
        throw new RuntimeException("No authenticated user found");
    }

    @Bean
    @Scope("prototype")
    public EditorConfig editorConfig() {
        EditorConfig config = new EditorConfig();
        config.setUser(currentUser());
        config.setCallbackUrl(docserviceSite + "/callback");
        return config;
    }

    @Bean
    public String getDocServiceApiUrl() {
        return docserviceSite + docserviceApiUrl;
    }

    @Bean
    public String getDocServiceSite() {
        return docserviceSite;
    }

    @Bean
    public String getSupportedLanguages() {
        return supportedLanguages;
    }
}
