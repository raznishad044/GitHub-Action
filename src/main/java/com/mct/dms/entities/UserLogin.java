package com.mct.dms.entities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
