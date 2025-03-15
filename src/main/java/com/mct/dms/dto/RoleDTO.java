package com.mct.dms.dto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mct.dms.enumerator.ERole;


public class RoleDTO {

    private static final Logger log = LoggerFactory.getLogger(RoleDTO.class);

    private String role;

    public RoleDTO(ERole role) {
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public RoleDTO(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "RoleDTO{" +
                "role='" + role + '\'' +
                '}';
    }

    public RoleDTO() {
    }
}
