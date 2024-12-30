package com.mct.dms.services;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.dto.DocumentRequestDto;
import com.mct.dms.entities.Department;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.User;
import com.mct.dms.impl.EmailServiceImpl;
import com.mct.dms.repositories.DepartmentRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.validator.FileFormatValidator;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DocumentDataWithPermissionService {

    private static final Logger log = LoggerFactory.getLogger(DocumentDataWithPermissionService.class);


      @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailServiceImpl emailService;

    @Autowired
    private FileFormatValidator fileFormatValidator;

    @Autowired
    private PermissionForDocumentService permissionForDocumentService;

    // public DocumentEntity saveOrUpdateDocument(DocumentRequestDto documentRequestDto, MultipartFile file) {
    //     // Validate file format
    //     if (!fileFormatValidator.isSupportedFileType(file)) {
    //         throw new IllegalArgumentException("Unsupported file type: " + file.getOriginalFilename());
    //     }

    //     DocumentEntity documentEntity;
    //     if (documentRequestDto.getId() != null) {
    //         // Update an existing document
    //         documentEntity = documentRepository.findById(documentRequestDto.getId())
    //                 .orElseThrow(() -> new IllegalArgumentException("Document not found: " + documentRequestDto.getId()));
    //         incrementVersion(documentEntity);
    //     } else {
    //         // Create a new document
    //         documentEntity = new DocumentEntity();
    //         documentEntity.setCreatedBy(getLoggedInUsername());
    //         documentEntity.setCreatedDate(new Date());
    //         documentEntity.setVersion(1.0);
    //     }

    //     // Populate document fields
    //     documentEntity.setFileName(file.getOriginalFilename());
    //     documentEntity.setKeyword(documentRequestDto.getKeyword());
    //     documentEntity.setComment(documentRequestDto.getComment());
    //     documentEntity.setDescription(documentRequestDto.getDescription());

    //     // Assign departments
    //     List<Department> departments = departmentRepository.findAllById(documentRequestDto.getAssignToDepartmentIds());
    //     if (departments.isEmpty()) {
    //         throw new IllegalArgumentException("No departments found for the provided IDs.");
    //     }
    //     documentEntity.setAssignToDepartments(departments);

    //     // Assign owner
    //     User owner = userRepository.findById(documentRequestDto.getAssignToOwnerId())
    //             .orElseThrow(() -> new IllegalArgumentException("Owner not found: " + documentRequestDto.getAssignToOwnerId()));
    //     documentEntity.setAssignToOwner(owner);

    //     // Set notify user IDs
    //     documentEntity.setNotifyUserIds(documentRequestDto.getNotifyUsers());

    //     // Save file content
    //     try {
    //         documentEntity.setFileData(file.getBytes());
    //     } catch (IOException e) {
    //         throw new RuntimeException("Failed to read file: " + file.getOriginalFilename(), e);
    //     }

    //     // Save document and permissions
    //     DocumentEntity savedDocument = documentRepository.save(documentEntity);
    //     assignPermissions(savedDocument, owner);

    //     // Send notifications
    //     sendNotificationEmails(savedDocument);

    //     return savedDocument;
    // }

    // private void incrementVersion(DocumentEntity documentEntity) {
    //     documentEntity.setVersion(documentEntity.getVersion() + 0.1);
    // }

    // private String getLoggedInUsername() {
    //     Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    //     return authentication.getName();
    // }

    // private void assignPermissions(DocumentEntity savedDocument, User owner) {
    //     permissionForDocumentService.assignPermission(
    //             savedDocument.getId(),
    //             null,
    //             List.of(owner.getId()),
    //             List.of("ADMIN")
    //     );
    // }

    // private void sendNotificationEmails(DocumentEntity documentEntity) {
    //     for (Long userId : documentEntity.getNotifyUserIds()) {
    //         User user = userRepository.findById(userId)
    //                 .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
    //         emailService.sendEmail(
    //                 user.getEmail(),
    //                 "Document Updated: " + documentEntity.getFileName(),
    //                 "The document \"" + documentEntity.getFileName() + "\" has been updated.\n\nDetails:\n" + documentEntity.getDescription()
    //         );
    //     }
    // }

    public DocumentEntity saveOrUpdateDocument(DocumentRequestDto documentRequestDto, MultipartFile file) {
        // Validate file format
        if (!fileFormatValidator.isSupportedFileType(file)) {
            throw new IllegalArgumentException("Unsupported file type: " + file.getOriginalFilename());
        }

        DocumentEntity documentEntity;
        if (documentRequestDto.getId() != null) {
            // Update an existing document
            documentEntity = documentRepository.findById(documentRequestDto.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Document not found: " + documentRequestDto.getId()));
            incrementVersion(documentEntity);
        } else {
            // Create a new document
            documentEntity = new DocumentEntity();
            documentEntity.setCreatedBy(getLoggedInUsername());
            documentEntity.setCreatedDate(new Date());
            documentEntity.setVersion(1.0);
        }

        // Populate document fields
        documentEntity.setFileName(file.getOriginalFilename());
        documentEntity.setKeyword(documentRequestDto.getKeyword());
        documentEntity.setComment(documentRequestDto.getComment());
        documentEntity.setDescription(documentRequestDto.getDescription());

        // Assign departments
        List<Department> departments = departmentRepository.findAllById(documentRequestDto.getAssignToDepartmentIds());
        if (departments.isEmpty()) {
            throw new IllegalArgumentException("No departments found for the provided IDs.");
        }
        documentEntity.setAssignToDepartments(departments);

        // Assign owner
        User owner = userRepository.findById(documentRequestDto.getAssignToOwnerId())
                .orElseThrow(() -> new IllegalArgumentException("Owner not found: " + documentRequestDto.getAssignToOwnerId()));
        documentEntity.setAssignToOwner(owner);

        // Set notify user IDs
        documentEntity.setNotifyUserIds(documentRequestDto.getNotifyUsers());

        // Save file content
        try {
            documentEntity.setFileData(file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file: " + file.getOriginalFilename(), e);
        }

        // Save document and permissions
        DocumentEntity savedDocument = documentRepository.save(documentEntity);
        assignPermissions(savedDocument, owner, documentRequestDto);

        // Send notifications
        sendNotificationEmails(savedDocument);

        return savedDocument;
    }

    private void assignPermissions(DocumentEntity savedDocument, User owner, DocumentRequestDto documentRequestDto) {
        // Retrieve department IDs and roles from the document request DTO
        List<Long> departmentIds = savedDocument.getAssignToDepartments().stream()
                .map(Department::getId)
                .collect(Collectors.toList());
    
        List<String> departmentRoles = documentRequestDto.getDepartmentRoles(); // Ensure this field exists
    
        // Retrieve notified user IDs and roles from the document request DTO
        List<Long> notifiedUserIds = savedDocument.getNotifyUserIds();
        List<String> notifiedUserRoles = documentRequestDto.getNotifiedUserRoles(); // Ensure this field exists
    
        // Combine owner, department, and notified user IDs
        List<Long> userIds = new ArrayList<>(notifiedUserIds);
        userIds.add(owner.getId());
    
        // Combine roles for departments and users
        List<String> roles = new ArrayList<>();
        roles.addAll(departmentRoles);
        roles.addAll(notifiedUserRoles);
        roles.add("ADMIN"); // Default role for owner
    
        // Validate roles size
        int totalIds = departmentIds.size() + notifiedUserIds.size() + 1; // +1 for the owner
        if (roles.size() != totalIds) {
            throw new IllegalArgumentException("The number of roles must match the total number of departments, users, and owner.");
        }
    
        // Assign permissions using the permission service
        permissionForDocumentService.assignPermission(
                savedDocument.getId(),
                departmentIds,
                userIds,
                roles
        );
    }

    private void incrementVersion(DocumentEntity documentEntity) {
        documentEntity.setVersion(documentEntity.getVersion() + 0.1);
    }

    private String getLoggedInUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    private void sendNotificationEmails(DocumentEntity documentEntity) {
        for (Long userId : documentEntity.getNotifyUserIds()) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
            emailService.sendEmail(
                    user.getEmail(),
                    "Document Updated: " + documentEntity.getFileName(),
                    "The document \"" + documentEntity.getFileName() + "\" has been updated.\n\nDetails:\n" + documentEntity.getDescription()
            );
        }
    }
}
   

    // // Save or update a document
    // public DocumentEntity saveOrUpdateDocument(DocumentRequestDto documentRequestDto, MultipartFile file) {
    //     // Validate file format
    //     if (!fileFormatValidator.isSupportedFileType(file)) {
    //         throw new IllegalArgumentException("File type of '" + file.getOriginalFilename() + "' is not supported.");
    //     }

    //     DocumentEntity documentEntity;
    //     if (documentRequestDto.getId() != null) {
    //         // Update existing document
    //         documentEntity = documentRepository.findById(documentRequestDto.getId())
    //                 .orElseThrow(() -> new IllegalArgumentException("Document with ID " + documentRequestDto.getId() + " not found"));
    //         incrementVersion(documentEntity); // Increment version for updates
    //     } else {
    //         // Create a new document
    //         documentEntity = new DocumentEntity();
    //         documentEntity.setCreatedBy(getLoggedInUsername());
    //         documentEntity.setCreatedDate(new Date());
    //         documentEntity.setVersion(1.0); // Initial version for new documents
    //     }

    //     // Map fields from DTO to entity
    //     documentEntity.setFileName(file.getOriginalFilename());
    //     documentEntity.setKeyword(documentRequestDto.getKeyword());
    //     documentEntity.setComment(documentRequestDto.getComment());
    //     documentEntity.setDescription(documentRequestDto.getDescription());

    //     // Map departments
    //     List<Department> departments = departmentRepository.findAllById(documentRequestDto.getAssignToDepartmentIds());
    //     if (departments.isEmpty()) {
    //         throw new IllegalArgumentException("No departments found for the provided IDs.");
    //     }
    //     documentEntity.setAssignToDepartments(departments);

    //     // Map owner
    //     User owner = userRepository.findById(documentRequestDto.getAssignToOwnerId())
    //             .orElseThrow(() -> new IllegalArgumentException("Owner with ID " + documentRequestDto.getAssignToOwnerId() + " not found."));
    //     documentEntity.setAssignToOwner(owner);

    //     // Set notify user IDs
    //     documentEntity.setNotifyUserIds(documentRequestDto.getNotifyUsers());

    //     // Set file data
    //     try {
    //         documentEntity.setFileData(file.getBytes());
    //     } catch (Exception e) {
    //         throw new RuntimeException("Failed to read file content: " + file.getOriginalFilename(), e);
    //     }

    //     // Save the document
    //     DocumentEntity savedDocument = documentRepository.save(documentEntity);

    //     // Send notification emails
    //     sendNotificationEmails(savedDocument);

    //     return savedDocument;
    // }

    // // Increment version of a document
    // private void incrementVersion(DocumentEntity documentEntity) {
    //     double currentVersion = documentEntity.getVersion();
    //     documentEntity.setVersion(currentVersion + 0.1); // Increment by 0.1
    // }

    // // Get the username of the logged-in user
    // private String getLoggedInUsername() {
    //     Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    //     return authentication.getName();
    // }

    // // Send notification emails
    // private void sendNotificationEmails(DocumentEntity documentEntity) {
    //     for (Long userId : documentEntity.getNotifyUserIds()) {
    //         User user = userRepository.findById(userId)
    //                 .orElseThrow(() -> new IllegalArgumentException("User with ID " + userId + " not found."));

    //         String email = user.getEmail();
    //         String subject = "Document Updated: " + documentEntity.getFileName();
    //         String body = "The document \"" + documentEntity.getFileName() + "\" has been updated.\n\nDetails:\n" + documentEntity.getDescription();

    //         emailService.sendEmail(email, subject, body);
    //     }
    // }

