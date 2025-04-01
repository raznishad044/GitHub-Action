package com.mct.dms.dto;

import java.util.List;

import jakarta.persistence.NamedStoredProcedureQueries;
import lombok.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Builder

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class AuthResponseDTO {

    private static final Logger log = LoggerFactory.getLogger(AuthResponseDTO.class);

    private Long id;
    private String uid;
    private String email;
    private String displayName;
    private List<String> roles;
    private String token;
    private boolean activePassword;

}