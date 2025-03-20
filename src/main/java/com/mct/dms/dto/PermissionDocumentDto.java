package com.mct.dms.dto;

import java.util.List;

public class PermissionDocumentDto {

    private List<String> roles;

    public PermissionDocumentDto(List<String> roles) {
        this.roles = roles;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

}
