package com.mct.dms.dto;

import lombok.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class LoginRequestDTO {

    private static final Logger log = LoggerFactory.getLogger(LoginRequestDTO.class);

    private String email;
    private String password;

}
