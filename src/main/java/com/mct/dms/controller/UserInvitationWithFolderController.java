package com.mct.dms.controller;

import com.mct.dms.dto.InviteUserDTO;
import com.mct.dms.services.UserInvitationWithFolders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@RestController
@RequestMapping("/invite")
public class UserInvitationWithFolderController {
    private final UserInvitationWithFolders userInvitationService;

    @Autowired
    public UserInvitationWithFolderController(UserInvitationWithFolders userInvitationService) {
        this.userInvitationService = userInvitationService;
    }

    @PostMapping("/invite-with-department")
    public ResponseEntity<List<InviteUserDTO>> inviteUsersWithDepartment(@RequestBody List<InviteUserDTO> userInvitations) {
        List<InviteUserDTO> invitedUsers = userInvitationService.inviteUsersWithDepartment(userInvitations);
        return ResponseEntity.ok(invitedUsers);
    }
}
