package com.mct.dms.dto;

import lombok.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mct.dms.enumerator.ERole;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class RoleDTO {

    private static final Logger log = LoggerFactory.getLogger(RoleDTO.class);

    private String role;

    public RoleDTO(ERole role) {
    }
}
