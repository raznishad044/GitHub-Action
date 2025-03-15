package com.mct.dms.dto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mct.dms.entities.User;


public class LoginResponse {

    private static final Logger log = LoggerFactory.getLogger(LoginResponse.class);

    String message;
    Boolean status;

    private User registrationEntity;

    public LoginResponse(String message, Boolean status, User registrationEntity) {
        super();
        this.message = message;
        this.status = status;
        this.registrationEntity = registrationEntity;
    }

    public LoginResponse() {

    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public void setRegistrationEntity(User registrationEntity) {
        this.registrationEntity = registrationEntity;
    }

    public String getMessage() {
        return message;
    }

    public Boolean getStatus() {
        return status;
    }

    public User getRegistrationEntity() {
        return registrationEntity;
    }
}
