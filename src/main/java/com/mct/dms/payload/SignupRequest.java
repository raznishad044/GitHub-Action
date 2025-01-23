package com.mct.dms.payload;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;

@Setter
@Getter
public class SignupRequest {

    @NotBlank
    @Size(max = 50)
    @Email
    private String email;

    @Getter
    private String organizationName;

    @NotBlank(message = "Organization domain cannot be empty")
    // @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$", message = "Organization domain should be a valid email format")
    private String organizationDomain;

    @Min(value = 1, message = "Organization size must be at least 1")
    @Max(value = 10000, message = "Organization size cannot exceed 10,000")
    private int organizationSize;

    @NonNull
    @NotBlank(message = "First and last name cannot be empty")
    // @Size(min = 2, max = 100, message = "full name must be between 2 and 100 characters")
    private String fullName;

    @NotBlank(message = "Display name cannot be empty")
    private String displayName;

    @Getter
    @Setter
    private String token;

    public @NotBlank
    @Size(max = 50)
    @Email
    String getEmail() {
        return email;
    }

    public void setEmail(@NotBlank @Size(max = 50) @Email String email) {
        this.email = email;
    }

    public @NotBlank(message = "Organization domain cannot be empty")
    String getOrganizationDomain() {
        return organizationDomain;
    }

    public void setOrganizationDomain(@NotBlank(message = "Organization domain cannot be empty") String organizationDomain) {
        this.organizationDomain = organizationDomain;
    }

    @Min(value = 1, message = "Organization size must be at least 1")
    @Max(value = 10000, message = "Organization size cannot exceed 10,000")
    public int getOrganizationSize() {
        return organizationSize;
    }

    public void setOrganizationSize(@Min(value = 1, message = "Organization size must be at least 1") @Max(value = 10000, message = "Organization size cannot exceed 10,000") int organizationSize) {
        this.organizationSize = organizationSize;
    }

    public @NonNull
    @NotBlank(message = "First and last name cannot be empty")
    String getFullName() {
        return fullName;
    }

    public void setFullName(@NonNull @NotBlank(message = "First and last name cannot be empty") String fullName) {
        this.fullName = fullName;
    }

    public @NotBlank(message = "Display name cannot be empty")
    String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(@NotBlank(message = "Display name cannot be empty") String displayName) {
        this.displayName = displayName;
    }
}
