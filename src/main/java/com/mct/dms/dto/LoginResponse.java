package com.mct.dms.dto;

import com.mct.dms.entities.AdminRegistration;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Data
public class LoginResponse {

    String message;
    Boolean status;

    private AdminRegistration registrationEntity;
    public LoginResponse(String message, Boolean status, AdminRegistration registrationEntity)
    {
        super();
        this.message = message;
        this.status = status;
        this.registrationEntity =registrationEntity;
    }

    public LoginResponse() {

    }
}
