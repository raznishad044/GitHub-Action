package com.mct.dms.entities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mct.dms.controller.UserController;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserLogin {

    private static final Logger log = LoggerFactory.getLogger(UserLogin.class);

    private String email;
    private String password;
}