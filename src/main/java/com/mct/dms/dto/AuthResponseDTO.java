package com.mct.dms.dto;

import lombok.Builder;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;


@Builder
@Data
public class AuthResponseDTO {

    private static final Logger log = LoggerFactory.getLogger(AuthResponseDTO.class);

    private Long id;
    private String uid;
    private String email;
    private String displayName;
    private List<String> roles;
    private String token;
    private boolean active;
    private String adUserPrincipalName;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getAdUserPrincipalName() {
        return adUserPrincipalName;
    }

    public void setAdUserPrincipalName(String adUserPrincipalName) {
        this.adUserPrincipalName = adUserPrincipalName;
    }

    public AuthResponseDTO() {
    }

    public AuthResponseDTO(Long id, String uid, String email, String displayName, List<String> roles, String token, boolean active, String adUserPrincipalName) {
        this.id = id;
        this.uid = uid;
        this.email = email;
        this.displayName = displayName;
        this.roles = roles;
        this.token = token;
        this.active = active;
        this.adUserPrincipalName = adUserPrincipalName;
    }

    @Override
    public String toString() {
        return "AuthResponseDTO{" +
                "id=" + id +
                ", uid='" + uid + '\'' +
                ", email='" + email + '\'' +
                ", displayName='" + displayName + '\'' +
                ", roles=" + roles +
                ", token='" + token + '\'' +
                ", active=" + active +
                ", adUserPrincipalName='" + adUserPrincipalName + '\'' +
                '}';
    }
}
