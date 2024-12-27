package com.mct.dms.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.mct.dms.entities.Department;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.PermissionForDocument;
import com.mct.dms.entities.Roles;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.DepartmentRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.PermissionRepo;
import com.mct.dms.repositories.UserRepository;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class PermissionForDocumentService {

    private static final Logger logger = LoggerFactory.getLogger(PermissionForDocumentService.class);

   @Autowired
    private PermissionRepo permissionForDocumentRepository;
    
    @Autowired
    private DocumentRepository documentRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Autowired
    private UserRepository userRepository;

    /**
     * Assigns individual permissions for multiple departments and users for a document.
     *
     * @param documentId   The ID of the document.
     * @param departmentIds The list of department IDs to assign permissions to.
     * @param userIds       The list of user IDs to assign permissions to.
     * @param roles         The list of roles for departments and users.
     * @return List of created PermissionForDocument objects.
     */
      @Transactional
      public List<PermissionForDocument> assignPermission(
        Long documentId,
        List<Long> departmentIds,
        List<Long> userIds,
        List<String> roles) {

     try {
        // Retrieve the document
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

        // Validate roles size against departmentIds and userIds
        int totalIds = (departmentIds != null ? departmentIds.size() : 0) + (userIds != null ? userIds.size() : 0);
        if (roles == null || roles.size() != totalIds) {
            throw new IllegalArgumentException("The number of roles must match the total number of departments and users.");
        }

        List<PermissionForDocument> permissions = new ArrayList<>();
        int roleIndex = 0; // To track roles alignment

        // Assign permissions to departments
        if (departmentIds != null && !departmentIds.isEmpty()) {
            for (Long departmentId : departmentIds) {
                Optional<Department> departmentOpt = departmentRepository.findById(departmentId);
                if (departmentOpt.isPresent()) {
                    Department department = departmentOpt.get();
                    String role = roles.get(roleIndex++);
                    PermissionForDocument permission = createPermission(document, department, null, role);
                    permissions.add(permission);
                } else {
                    logger.warn("Department not found for ID: " + departmentId);
                }
            }
        }

        // Assign permissions to users
        if (userIds != null && !userIds.isEmpty()) {
            for (Long userId : userIds) {
                Optional<User> userOpt = userRepository.findById(userId);
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    String role = roles.get(roleIndex++);
                    PermissionForDocument permission = createPermission(document, null, user, role);
                    permissions.add(permission);
                } else {
                    logger.warn("User not found for ID: " + userId);
                }
            }
        }

        // Save all permissions
        permissionForDocumentRepository.saveAll(permissions);
        return permissions;

     } catch (IllegalArgumentException e) {
        logger.error("Error assigning permissions: " + e.getMessage());
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
     } catch (Exception e) {
        logger.error("Unexpected error occurred: " + e.getMessage(), e);
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", e);
     }  
        }

      private PermissionForDocument createPermission(DocumentEntity document, Department department, User user, String role) {
    PermissionForDocument permission = new PermissionForDocument();
    permission.setDocument(document);
    permission.setDepartment(department);
    permission.setUser(user); 

    Roles roleEnum = Roles.valueOf(role.toUpperCase());
    permission.setRoles(roleEnum);

    // Set permissions based on role
    switch (roleEnum) {
        case ADMIN:
            permission.setCanRead(true);
            permission.setCanWrite(true);
            permission.setCanEdit(true);
            permission.setCanDownload(true);
            permission.setCanDelete(true);
            break;
        case WRITE:
            permission.setCanRead(true);
            permission.setCanWrite(true);
            permission.setCanEdit(false);
            permission.setCanDownload(true);
            permission.setCanDelete(false);
            break;
        case READ:
            permission.setCanRead(true);
            permission.setCanWrite(false);
            permission.setCanEdit(false);
            permission.setCanDownload(true);
            permission.setCanDelete(false);
            break;
        case VIEW:
            permission.setCanRead(true);
            permission.setCanWrite(false);
            permission.setCanEdit(false);
            permission.setCanDownload(false);
            permission.setCanDelete(false);
            break;
        case FORBIDDEN:
            permission.setCanRead(false);
            permission.setCanWrite(false);
            permission.setCanEdit(false);
            permission.setCanDownload(false);
            permission.setCanDelete(false);
            break;
        default:
            throw new IllegalArgumentException("Invalid role provided.");
    }
    return permission;
}
}
