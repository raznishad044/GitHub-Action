package com.mct.dms.dto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mct.dms.controller.UserController;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SetPasswordDTO {
    private static final Logger log = LoggerFactory.getLogger(SetPasswordDTO.class);

    @NotBlank(message = "Token cannot be empty")
    private String token;

    @NotBlank(message = "Password cannot be empty")
    @Size(min = 6, message = "Password must be at least 6 characters long")
    private String password;

    @NotBlank(message = "Confirm password cannot be empty")
    private String confirmPassword;

    // Constructors, getters, and setters

    // Optionally, you can add logic to ensure password and confirmPassword match
}
