package com.mct.dms.dto;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mct.dms.controller.UserController;
import com.mct.dms.enumerator.AdminRole;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class RoleDTO {

    private static final Logger log = LoggerFactory.getLogger(RoleDTO.class);

    private String userRole;

    public RoleDTO(AdminRole userRole) {
    }
}
