package com.mct.dms.dto;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



public class AuthResponseDTO {

    private static final Logger log = LoggerFactory.getLogger(AuthResponseDTO.class);


    private Long id;
    private String email;
    private String displayName;
    private List<String> roles;
    private String token;


    public AuthResponseDTO(Long id, String email, String username, List<String> roles, String token) {
        this.id = id;
        this.email = email;
        this.displayName = username;
        this.roles = roles;
        this.token = token;
    }


    public Long getId() {
        return id;
    }


    public void setId(Long id) {
        this.id = id;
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

    

}
