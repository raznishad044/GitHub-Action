package com.mct.dms.dto;

import java.util.HashSet;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mct.dms.enumerator.ERole;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;


public class UserResponseDTO1 {

    private static final Logger log = LoggerFactory.getLogger(UserResponseDTO1.class);
    private Long id;
    private String displayName;
    private String email;
    private boolean active;
    @Enumerated(EnumType.STRING)
    private Set<ERole> role;

    // Constructor to map InviteUserDTO to UserResponseDTO1
    public UserResponseDTO1(InviteUserDTO inviteUserDTO) {
        this.displayName = inviteUserDTO.getFullName();
        this.email = inviteUserDTO.getEmail();
        this.active = false; // Assuming default active status is false, adjust as needed
        this.role = new HashSet<>(); // Initialize with an empty set or populate based on your logic
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Set<ERole> getRole() {
        return role;
    }

    public void setRole(Set<ERole> role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "UserResponseDTO1{" +
                "id=" + id +
                ", displayName='" + displayName + '\'' +
                ", email='" + email + '\'' +
                ", active=" + active +
                ", role=" + role +
                '}';
    }

    public UserResponseDTO1(Long id, String displayName, String email, boolean active, Set<ERole> role) {
        this.id = id;
        this.displayName = displayName;
        this.email = email;
        this.active = active;
        this.role = role;
    }

    public UserResponseDTO1() {
    }
}
