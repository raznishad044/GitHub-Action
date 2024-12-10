package com.mct.dms.dto;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class AuthResponseDTO {

    private static final Logger log = LoggerFactory.getLogger(AuthResponseDTO.class);


    private Long id;
    private String email;
    private String displayName;
    private List<String> roles;
    private String token;
    private boolean isActive;
    

}
