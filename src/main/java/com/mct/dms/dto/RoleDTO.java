package com.mct.dms.dto;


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

    private String userRole;

    public RoleDTO(AdminRole userRole) {
    }
}
