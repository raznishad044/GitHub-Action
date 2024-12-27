package com.mct.dms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.dto.PermissionRequestDto;
import com.mct.dms.entities.PermissionForDocument;
import com.mct.dms.services.PermissionForDocumentService;

@RestController
@RequestMapping("/permission")
public class PermissionForDocumentController {

    @Autowired
    private PermissionForDocumentService permissionForDocumentService;

    /**
     * Endpoint to assign permissions to departments and users for a single document.
     *
     * @param request The request body containing the documentId, departmentIds, userIds, and roles.
     * @return List of created PermissionForDocument objects.
     */
    @PostMapping("/assign")
    public ResponseEntity<?> assignPermissions(@RequestBody PermissionRequestDto request) {
        try {
            // Input validation
            if (request.getRoles().size() != (request.getDepartmentIds().size() + request.getUserIds().size())) {
                return ResponseEntity.badRequest().body("The number of roles must match the total number of departments and users.");
            }
    
            // Call service method to assign permissions
            List<PermissionForDocument> permissions = permissionForDocumentService.assignPermission(
                    request.getDocumentId(),
                    request.getDepartmentIds(),
                    request.getUserIds(),
                    request.getRoles()
            );
    
            // Return response with the list of created permissions
            return ResponseEntity.status(HttpStatus.CREATED).body(permissions);
    
        } catch (IllegalArgumentException e) {
            // Log and return a descriptive error message for bad requests
            System.err.println("Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            // Log the unexpected error and return an internal server error
            System.err.println("Unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body("An unexpected error occurred. Please contact support.");
        }
    }
}