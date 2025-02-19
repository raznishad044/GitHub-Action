package com.mct.dms.dto;

import com.mct.dms.enumerator.ERole;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class InviteUserDTO {

    private Long id;

    private String email;

    private String fullName;

    private ERole role;
    private String groupName;

    private String departmentName; // Optional

    private boolean active =false;  // Added the active field
    private boolean folderCreated;
    private String message;

    public InviteUserDTO(Long id, String email, String fullName, ERole role, String departmentName, boolean active, boolean folderCreated,String message) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.departmentName = departmentName;
        this.active = active;
        this.folderCreated = folderCreated;
        this.message=message;
    }

}
