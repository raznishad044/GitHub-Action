package com.mct.dms.dto;

import java.util.HashSet;
import java.util.Set;

import com.mct.dms.enumerator.ERole;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDTO1 {
    private Long id;
    private String name;
    private String email;
    private boolean isActive;
    @Enumerated(EnumType.STRING)
    private Set<ERole> role;

    // Constructor to map InviteUserDTO to UserResponseDTO1
    public UserResponseDTO1(InviteUserDTO inviteUserDTO) {
        this.name = inviteUserDTO.getName();
        this.email = inviteUserDTO.getEmail();
        this.isActive = false; // Assuming default active status is false, adjust as needed
        this.role = new HashSet<>(); // Initialize with an empty set or populate based on your logic
    }

}