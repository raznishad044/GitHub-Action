package com.mct.dms.dto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mct.dms.enumerator.ERole;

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

public class UserRequestDTO {

    private static final Logger log = LoggerFactory.getLogger(UserRequestDTO.class);


    private Long id;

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

    private boolean active=false;

    @Min(value = 1, message = "Organization size must be at least 1")
    @Max(value = 10000, message = "Organization size cannot exceed 10,000")
    private int organizationSize;

    private String groupName;
    private ERole role;

    private String token;
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }





    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public @NonNull String getFullName() {
        return fullName;
    }

    public void setFullName(@NonNull String fullName) {
        this.fullName = fullName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public @NonNull String getEmail() {
        return email;
    }

    public void setEmail(@NonNull String email) {
        this.email = email;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getOrganizationDomain() {
        return organizationDomain;
    }

    public void setOrganizationDomain(String organizationDomain) {
        this.organizationDomain = organizationDomain;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getOrganizationSize() {
        return organizationSize;
    }

    public void setOrganizationSize(int organizationSize) {
        this.organizationSize = organizationSize;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public ERole getRole() {
        return role;
    }

    public void setRole(ERole role) {
        this.role = role;
    }


    public UserRequestDTO() {
    }

    public UserRequestDTO(Long id, @NonNull String fullName, String displayName, @NonNull String email, String organizationName, String organizationDomain, boolean active, int organizationSize, String groupName, ERole role, String token) {
        this.id = id;
        this.fullName = fullName;
        this.displayName = displayName;
        this.email = email;
        this.organizationName = organizationName;
        this.organizationDomain = organizationDomain;
        this.active = active;
        this.organizationSize = organizationSize;
        this.groupName = groupName;
        this.role = role;
        this.token = token;
    }

    @Override
    public String toString() {
        return "UserRequestDTO{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", displayName='" + displayName + '\'' +
                ", email='" + email + '\'' +
                ", organizationName='" + organizationName + '\'' +
                ", organizationDomain='" + organizationDomain + '\'' +
                ", active=" + active +
                ", organizationSize=" + organizationSize +
                ", groupName='" + groupName + '\'' +
                ", role=" + role +
                ", token='" + token + '\'' +
                '}';
    }
}
