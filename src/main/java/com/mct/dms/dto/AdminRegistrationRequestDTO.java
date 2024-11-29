package com.mct.dms.dto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mct.dms.controller.UserController;
import com.mct.dms.entities.UserLogin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AdminRegistrationRequestDTO {
    private static final Logger log = LoggerFactory.getLogger(AdminRegistrationRequestDTO.class);

    @NonNull
    @NotBlank(message = "First and last name cannot be empty")
    private String fullName;

    @NotBlank(message = "Display name cannot be empty")
    private String displayName;

    @NonNull
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email cannot be empty")
    // @ValidEmailDomain
    private String email;

    @NotBlank(message = "Organization name cannot be empty")
    private String organizationName;

    @NotBlank(message = "Organization domain cannot be empty")
    private String organizationDomain;

    @Min(value = 1, message = "Organization size must be at least 1")
    @Max(value = 10000, message = "Organization size cannot exceed 10,000")
    private int organizationSize;

    // Optionally include roles if admins assign roles

    // Constructors, getters, and setters


}
