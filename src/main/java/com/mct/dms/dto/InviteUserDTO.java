package com.mct.dms.dto;

import com.mct.dms.enumerator.ERole;


public class InviteUserDTO {

    private Long id;

    private String email;

    private String fullName;

    private ERole role;
    private String groupName;

    private String departmentName; // Optional

    private boolean active =false;  // Added the active field
    private String password;

    private String adUserPrincipalName;

    private String userEmail;

    public String getAdUserPrincipalName() {
        return adUserPrincipalName;
    }

    public void setAdUserPrincipalName(String adUserPrincipalName) {
        this.adUserPrincipalName = adUserPrincipalName;
    }

    public InviteUserDTO(Long id) {
        this.id = id;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public ERole getRole() {
        return role;
    }

    public void setRole(ERole role) {
        this.role = role;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public InviteUserDTO() {
    }

    public InviteUserDTO(Long id, String email, String fullName, ERole role, String groupName, String departmentName, boolean active, String password, String adUserPrincipalName, String userEmail) {
        this.id = id;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.groupName = groupName;
        this.departmentName = departmentName;
        this.active = active;
        this.password = password;
        this.adUserPrincipalName = adUserPrincipalName;
        this.userEmail = userEmail;
    }

    @Override
    public String toString() {
        return "InviteUserDTO{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role=" + role +
                ", groupName='" + groupName + '\'' +
                ", departmentName='" + departmentName + '\'' +
                ", active=" + active +
                ", password='" + password + '\'' +
                ", adUserPrincipalName='" + adUserPrincipalName + '\'' +
                ", userEmail='" + userEmail + '\'' +
                '}';
    }
}
