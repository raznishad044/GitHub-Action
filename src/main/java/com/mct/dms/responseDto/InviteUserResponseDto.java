package com.mct.dms.responseDto;

import com.mct.dms.dto.InviteUserDTO;
import java.util.List;

public class InviteUserResponseDto {
    private List<InviteUserDTO> successfullyRegisteredUsers;
    private List<String> existingEmails;
    private List<String> existingAdUserPrincipalNames;
    private List<String> existingUserEmails;

    // Getters and setters
    public List<InviteUserDTO> getSuccessfullyRegisteredUsers() {
        return successfullyRegisteredUsers;
    }

    public void setSuccessfullyRegisteredUsers(List<InviteUserDTO> successfullyRegisteredUsers) {
        this.successfullyRegisteredUsers = successfullyRegisteredUsers;
    }

    public List<String> getExistingEmails() {
        return existingEmails;
    }

    public void setExistingEmails(List<String> existingEmails) {
        this.existingEmails = existingEmails;
    }

    public List<String> getExistingAdUserPrincipalNames() {
        return existingAdUserPrincipalNames;
    }

    public void setExistingAdUserPrincipalNames(List<String> existingAdUserPrincipalNames) {
        this.existingAdUserPrincipalNames = existingAdUserPrincipalNames;
    }

    public List<String> getExistingUserEmails() {
        return existingUserEmails;
    }

    public void setExistingUserEmails(List<String> existingUserEmails) {

    }

    public void setFailedEmails(List<String> failedEmails) {
    }
}