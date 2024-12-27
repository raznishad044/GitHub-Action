package com.mct.dms.dto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mct.dms.controller.UserController;
import com.mct.dms.entities.User;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Data
public class LoginResponse {

    private static final Logger log = LoggerFactory.getLogger(LoginResponse.class);

    String message;
    Boolean status;

    private User registrationEntity;
    public LoginResponse(String message, Boolean status, User registrationEntity)
    {
        super();
        this.message = message;
        this.status = status;
        this.registrationEntity =registrationEntity;
    }

    public LoginResponse() {

    }
}
