package com.mct.dms.entities;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mct.dms.controller.UserController;
import com.mct.dms.enumerator.AdminRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Data
@Table(name="admin", schema="dmsdb")
public class AdminRegistration {

    private static final Logger log = LoggerFactory.getLogger(AdminRegistration.class);

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;


    @NonNull
    @NotBlank(message = "First and last name cannot be empty")
    // @Size(min = 2, max = 100, message = "full name must be between 2 and 100 characters")
    private String fullName;

    @NotBlank(message = "Display name cannot be empty")
    private String displayName;

    @NonNull
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email cannot be empty")
    @Column(unique = true)
    private String email;

    @NotBlank(message = "Organization name cannot be empty")
    private String organizationName;
    private boolean isActive=false;

    @NotBlank(message = "Organization domain cannot be empty")
    // @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "Organization domain should be a valid email format")
    private String organizationDomain;

    @Min(value = 1, message = "Organization size must be at least 1")
    @Max(value = 10000, message = "Organization size cannot exceed 10,000")
    private int organizationSize;

    private String  token;

    private String password;

    @Transient
    private String confirmPassword;

    @Enumerated(EnumType.STRING)
    private AdminRole userRole;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime tokenExpiryDate; // Token expiry date






    public <E> AdminRegistration(String email, String password, ArrayList<E> es) {
    }

    public AdminRegistration(String email, String displayName, String fullName) {
    }

    public AdminRegistration(AdminRole providedRole) {
    }

    public void setRoles(Set<AdminRegistration> roles) {
    }
}
