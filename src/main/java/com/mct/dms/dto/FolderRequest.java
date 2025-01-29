package com.mct.dms.dto;

import lombok.Data;
import org.springframework.stereotype.Component;

@Data
@Component
public class FolderRequest {

    private String name;
    private String description;
    private String permissions; // Example: ["READ", "WRITE"]


    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public String getPermissions() {
        return permissions;
    }
    public void setPermissions(String permissions) {
        this.permissions = permissions;
    }


}
