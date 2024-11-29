package com.mct.dms.dto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mct.dms.controller.UserController;
import com.mct.dms.enumerator.ERole;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Setter
@Getter
@NoArgsConstructor
public class InviteUserDTO {

    private static final Logger log = LoggerFactory.getLogger(InviteUserDTO.class);

    private String displayName;
    private String email;
    private ERole role;
    private String department;
    public InviteUserDTO(String displayName, String email, String department, ERole role) {
        this.displayName = displayName;
        this.email = email;
        this.role = role;
        this.department = department;
    }

    

}
