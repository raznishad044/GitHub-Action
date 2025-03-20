package com.mct.dms.services;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.dto.DocumentGetDto;
import com.mct.dms.entities.Department;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.DocumentLinkEntity;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.Notification;
import com.mct.dms.entities.PermissionForDocument;
import com.mct.dms.entities.User;
import com.mct.dms.impl.EmailServiceImpl;
import com.mct.dms.repositories.DepartmentRepository;
import com.mct.dms.repositories.DocumentLinkRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.FolderRepository;
import com.mct.dms.repositories.NotificationRepository;
import com.mct.dms.repositories.PermissionRepo;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.validators.FileFormatValidator;

import jakarta.transaction.Transactional;

@Service
public class DocumentFileService {
    private static final Logger log = LoggerFactory.getLogger(DocumentFileService.class);

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailServiceImpl emailService;

    @Autowired
    private PermissionRepo permissionRepo;

    @Autowired
    private FolderRepository folderRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private DocumentLinkRepository documentLinkRepository;

    @Value("${files.storage}")
    private String baseFolderPath;

//    public List<DocumentEntity> saveFilesWithValidation(List<MultipartFile> files) {
//        List<DocumentEntity> savedDocuments = new ArrayList<>();
//
//        // Validate all files' formats and process them
//        for (MultipartFile file : files) {
//            // Validate file format
//            if (!FileFormatValidator.isSupportedFileType(file)) {
//                throw new IllegalArgumentException("File type of '" + file.getOriginalFilename() + "' is not supported.");
//            }
//
//            // Save file and add the document entity to the list
//            DocumentEntity documentEntity = saveFile(file);
//            savedDocuments.add(documentEntity);
//            auditLogService.logAction("File saved", "Document", documentEntity.getId(), documentEntity.getCreatedBy());
//        }
//
//        return savedDocuments;
//    }


    public List<DocumentEntity> saveFilesWithValidation(List<MultipartFile> files,  Folder folderId ) {
        List<DocumentEntity> savedDocuments = new ArrayList<>();

        // Check if the folder exists
        Optional<Folder> folderOptional = folderRepository.findById(folderId.getId());
        if (!folderOptional.isPresent()) {
            log.error("Folder not found with ID: " + folderId);
            return savedDocuments;
        }
        Folder folder = folderOptional.get();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Optional<User> userOptional = userRepository.findByEmail(email);

        if (!userOptional.isPresent()) {
            log.error("User not found: " + email);
            return savedDocuments;
        }

        User user = userOptional.get();

        for (MultipartFile file : files) {
            try {
                // Validate file format
                if (!FileFormatValidator.isSupportedFileType(file)) {
                    log.warn("Invalid file format: " + file.getOriginalFilename());
                    continue;
                }

                // Define the target path in the base directory
                Path targetPath = Paths.get(baseFolderPath, file.getOriginalFilename());

                // Save the file to the base directory
                Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

                // Create and save the document entity
                DocumentEntity document = new DocumentEntity();
                document.setFileName(file.getOriginalFilename());
                document.setFilePath(targetPath.toString());
                document.setUser(user);
                document.setUploadDate(new Date());
                document.setCreatedDate(new Date());// Ensure createdDate is set
                document.setCreatedBy(user.getEmail());
                document.setVersion(BigDecimal.valueOf(1.0));
                document.setFolder(folder);

                // Ensure assignToDepartments is initialized before use
                if (document.getAssignToDepartments() == null) {
                    document.setAssignToDepartments(new ArrayList<>());
                }

                documentRepository.save(document);
                savedDocuments.add(document);

                log.info("File saved successfully: " + file.getOriginalFilename());

            } catch (IOException e) {
                log.error("Error saving file: " + file.getOriginalFilename(), e);
            }
        }

        return savedDocuments;
    }



    /**
     * Saves a single file and returns the document details.
     *
     * @param file the file to be saved
     * @return the saved DocumentEntity with file details
     */
    private DocumentEntity saveFile(MultipartFile file) {
        // Check if file format is supported (optional, as already validated in saveFilesWithValidation)
        if (!FileFormatValidator.isSupportedFileType(file)) {
            throw new IllegalArgumentException("File type is not supported.");
        }

        DocumentEntity documentEntity = new DocumentEntity();
        String fileName = file.getOriginalFilename();

        // Check if the file already exists in the repository
        if (documentRepository.existsByFileName(fileName)) {
            Optional<DocumentEntity> existingFile = documentRepository.findByFileName(fileName);
            if (existingFile.isPresent()) {
                documentEntity = existingFile.get();
                documentEntity.setVersion(BigDecimal.valueOf(incrementVersion(documentEntity.getVersion())));
            }
        } else {
            documentEntity.setVersion(BigDecimal.valueOf(1.0));
        }

        // **Get the current logged-in user's username**
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUsername = authentication.getName();

        // Set document details
        documentEntity.setCreatedBy(loggedInUsername); // Automatically set the createdBy field
        documentEntity.setFileName(fileName);
        documentEntity.setCreatedDate(new Date());

        try {
            Path directoryPath = Paths.get(baseFolderPath);
            if (!Files.exists(directoryPath)) {
                Files.createDirectories(directoryPath);
            }

            // Save the file to the specified directory
            Path filePath = Paths.get(baseFolderPath, fileName);
            Files.write(filePath, file.getBytes());

            // Set the file path in the document entity
            documentEntity.setFilePath(filePath.toString());


            // documentEntity.setFileData(filePath.toString());
        } catch (Exception e) {
            throw new RuntimeException("Failed to read file content: " + fileName, e);
        }

        DocumentEntity savedDocument = documentRepository.save(documentEntity);
        auditLogService.logAction("Document saved  successfully", "Document", savedDocument.getId(), loggedInUsername);
        // Save the document in the repository and return the saved document
        return documentRepository.save(documentEntity);
    }

    private Double incrementVersion(BigDecimal currentVersion) {
        BigDecimal newVersion = new BigDecimal(String.valueOf(currentVersion)).add(BigDecimal.valueOf(0.1));
        return newVersion.doubleValue();
    }

    public Optional<DocumentEntity> getById(Long id) {

        return documentRepository.findById(id);
    }

    public BigDecimal incrementVersions(BigDecimal currentVersion) {
        // Use BigDecimal.valueOf to create a BigDecimal from a double
        BigDecimal increment = BigDecimal.valueOf(0.1);
        // Add the increment to the current version
        BigDecimal newVersion = currentVersion.add(increment);
        // Return the new version as a BigDecimal
        return newVersion;
    }

    public List<DocumentGetDto> getAllDocuments() {
        List<DocumentEntity> entities = documentRepository.findAll().stream()
                .filter(doc -> !doc.isArchived()) // Exclude archived documents
                .collect(Collectors.toList());

        return entities.stream().map(entity -> {
            DocumentGetDto dto = new DocumentGetDto();
            dto.setId(entity.getId());
            dto.setFileName(entity.getFileName());
            dto.setAssignToDepartmentIds(entity.getAssignToDepartments()
                    .stream()
                    .map(Department::getId)
                    .toList());
            dto.setCreatedBy(entity.getCreatedBy());
            dto.setCreatedDate(new java.sql.Date(entity.getCreatedDate().getTime()));
            dto.setAssignToOwnerId(entity.getAssignToOwner() != null ? entity.getAssignToOwner().getId() : null);
            dto.setKeyword(entity.getKeyword());
            dto.setDescription(entity.getDescription());
            dto.setVersion(entity.getVersion());
            dto.setFilePath(entity.getFilePath());
            dto.setComment(entity.getComment());
            dto.setModifiedDate(entity.getModifiedDate());
            return dto;
        }).collect(Collectors.toList());
    }

    public List<DocumentEntity> findByKeyword(String keyword) {
        return documentRepository.findByKeyword(keyword).stream()
                .filter(doc -> !doc.isArchived()) // Exclude archived documents
                .collect(Collectors.toList());
    }

    public List<String> checkDocumentMappings(Long documentId) {
        List<String> mappings = new ArrayList<>();

        // Check permissions
        List<PermissionForDocument> permissions = permissionRepo.findByDocumentId(documentId);
        if (!permissions.isEmpty()) {
            mappings.add("Permissions");
        }

        // Check if the document is in any folders
        List<Folder> folders = folderRepository.findByDocumentId(documentId);
        if (!folders.isEmpty()) {
            mappings.add("Folders");
        }
        return mappings;
    }


//    public void deleteById(Long id) {
//        List<String> mappings = checkDocumentMappings(id);
//        if (!mappings.isEmpty()) {
//            throw new IllegalStateException("Cannot delete document. It is mapped to: " + String.join(", ", mappings));
//        }
//
//        documentRepository.deleteById(id);
//        auditLogService.logAction("Document deleted", "Document", id, getLoggedInUserEmail());
//    }


    public void deleteById(Long id) {
        DocumentEntity document = documentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + id));

        // Check if the document is mapped to any folders
        List<String> mappings = checkDocumentMappings(id);
        if (!mappings.isEmpty()) {
            // Remove or reassign mappings here
            for (String mapping : mappings) {
                // Example: Remove the mapping from the folder
                Folder folder = folderRepository.findByName(mapping);
                if (folder != null) {
                    folder.removeDocument(document);
                    folderRepository.save(folder);
                }
            }
        }

        // Proceed with deletion if mappings have been addressed
        try {
            deletePhysicalFile(document.getFilePath());
            documentRepository.delete(document);
            log.info("Successfully deleted document with ID: {}", id);
        } catch (IOException e) {
            log.error("Failed to delete physical file for document ID: {}", id, e);
            throw new RuntimeException("Failed to delete physical file: " + e.getMessage(), e);
        }
    }

    @Transactional
    public DocumentEntity moveDocumentToFolder(Long documentId, Long folderId) {
    // Fetch document by ID
    DocumentEntity documentEntity = documentRepository.findById(documentId)
            .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

    // Fetch target folder by ID
    Folder folder = folderRepository.findById(folderId)
            .orElseThrow(() -> new IllegalArgumentException("Folder not found with ID: " + folderId));

    // ✅ Only update the folder reference, do NOT change filePath
    documentEntity.setFolder(folder);

    // Save the updated entity
    DocumentEntity updatedDocument = documentRepository.save(documentEntity);

    // Log the action
    auditLogService.logAction("Document moved", "Document", updatedDocument.getId(), getLoggedInUserEmail());
    return updatedDocument;

}

public void archiveDocumentAndPermissions(Long documentId) {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

        if (isDocumentLinked(documentId)) {
            throw new IllegalStateException("Document is linked with other documents and cannot be delete. Firstly unlinked it then delete");
        }

        if (document.getWorkflowId() != null || document.getWorkflowTemplate() != null) {
            throw new IllegalStateException("Document is in use with an active workflow.");
        }
        document.setArchived(true);
        document.setDocumentArchievedDate(new Date());
        documentRepository.save(document);

        // Archive associated permissions
        List<PermissionForDocument> permissions = permissionRepo.findByDocumentId(documentId);
        for (PermissionForDocument permission : permissions) {
            permission.setArchived(true);
            permissionRepo.save(permission);
        }
        auditLogService.logAction("Document archived successfully", "Document", documentId, getLoggedInUserEmail());
    }
    public boolean isDocumentLinked(Long documentId) {
        // Query the document_links table to check if the document is linked
        List<DocumentLinkEntity> linkedDocuments = documentLinkRepository.findByLinkedDocumentId(documentId);
        return !linkedDocuments.isEmpty();
    }

    public void restoreArchivedDocumentById(Long documentId) {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

        if (!document.isArchived()) {
            throw new IllegalStateException("Document with ID: " + documentId + " is not archived.");
        }

        // Restore the document
        document.setArchived(false);
        documentRepository.save(document);

        // Restore associated permissions
        List<PermissionForDocument> permissions = permissionRepo.findByDocumentId(documentId);
        for (PermissionForDocument permission : permissions) {
            permission.setArchived(false);
            permissionRepo.save(permission);
        }
        auditLogService.logAction("Document restored from archived successfully", "Document", documentId, getLoggedInUserEmail());
    }

//    public void deleteArchivedDocuments() {
//        List<DocumentEntity> archivedDocuments = documentRepository.findAll().stream()
//                .filter(DocumentEntity::isArchived) // Select only archived documents
//                .collect(Collectors.toList());
//
//        for (DocumentEntity document : archivedDocuments) {
//            // Delete associated permissions
//            List<PermissionForDocument> permissions = permissionRepo.findByDocumentId(document.getId());
//            permissionRepo.deleteAll(permissions);
//
//            // Delete the document
//            documentRepository.delete(document);
//        }
//    }

    public void deleteArchivedDocumentById(Long documentId) {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

        try {
            // Delete physical file
            deletePhysicalFile(document.getFilePath());

            if (!document.isArchived()) {
                throw new IllegalStateException("Document with ID: " + documentId + " is not archived.");
            }
            List<Notification> notifications = notificationRepository.findByDocumentId(documentId);
            notificationRepository.deleteAll(notifications);


            // Delete document entity
            documentRepository.delete(document);

            log.info("Successfully deleted archived document with ID: {} and its physical file at {}",
                    documentId, document.getFilePath());
            auditLogService.logAction("Archived document deleted", "Document", documentId, getLoggedInUserEmail());

        } catch (IOException e) {
            log.error("Failed to delete physical file for archived document ID: {}", documentId, e);
            throw new RuntimeException("Failed to delete physical file: " + e.getMessage(), e);
        }
    }


    private void deletePhysicalFile(String filePath) throws IOException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path cannot be null or empty");
        }

        Path path = Paths.get(filePath);

        if (Files.exists(path)) {
            try {
                Files.delete(path);
                log.debug("Successfully deleted physical file: {}", filePath);
            } catch (IOException e) {
                log.error("Failed to delete physical file: {}", filePath, e);
                throw new IOException("Failed to delete physical file: " + filePath, e);
            }
        } else {
            log.warn("Physical file not found at path: {}", filePath);
        }
    }

    public List<DocumentGetDto> getArchivedDocuments() {
        List<DocumentEntity> archivedEntities = documentRepository.findAll().stream()
                .filter(DocumentEntity::isArchived)
                .collect(Collectors.toList());

        return archivedEntities.stream()
                .map(this::convertToDocumentGetDto)
                .collect(Collectors.toList());
    }

    public DocumentGetDto convertToDocumentGetDto(DocumentEntity entity) {
        DocumentGetDto dto = new DocumentGetDto();
        dto.setId(entity.getId());
        dto.setFileName(entity.getFileName());
        dto.setAssignToDepartmentIds(entity.getAssignToDepartments()
                .stream()
                .map(Department::getId)
                .toList());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedDate(new java.sql.Date(entity.getCreatedDate().getTime()));
        dto.setAssignToOwnerId(entity.getAssignToOwner() != null ?
                entity.getAssignToOwner().getId() : null);
        dto.setKeyword(entity.getKeyword());
        dto.setDescription(entity.getDescription());
        dto.setVersion(entity.getVersion());
        dto.setFilePath(entity.getFilePath());
        dto.setModifiedDate(entity.getModifiedDate());
        return dto;
    }

    public DocumentGetDto getDocumentById(Long documentId) {
        DocumentEntity documentEntity = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

        return convertToDocumentGetDto(documentEntity);
    }

    public List<DocumentGetDto> getArchivedDocumentsByCreatedBy(String createdBy) {
        log.info("Fetching archived documents created by user: {}", createdBy);

        // Fetch archived documents created by the specified user
        List<DocumentEntity> archivedDocuments = documentRepository.findArchivedDocumentsByCreatedBy(createdBy);

        return archivedDocuments.stream()
                .map(this::convertToDocumentGetDtos)
                .collect(Collectors.toList());
    }

    private DocumentGetDto convertToDocumentGetDtos(DocumentEntity entity) {
        DocumentGetDto dto = new DocumentGetDto();
        dto.setId(entity.getId());
        dto.setFileName(entity.getFileName());
        dto.setAssignToDepartmentIds(entity.getAssignToDepartments()
                .stream()
                .map(Department::getId)
                .toList());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedDate(new java.sql.Date(entity.getCreatedDate().getTime()));
        dto.setAssignToOwnerId(entity.getAssignToOwner() != null ?
                entity.getAssignToOwner().getId() : null);
        dto.setKeyword(entity.getKeyword());
        dto.setDescription(entity.getDescription());
        dto.setVersion(entity.getVersion());
        dto.setFilePath(entity.getFilePath());
        dto.setModifiedDate(entity.getModifiedDate());
        dto.setDocumentArchievedDate(entity.getDocumentArchievedDate());
        return dto;
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }
    public boolean isDocumentEncrypted(Long documentId) {
        return documentRepository.findById(documentId)
                .map(DocumentEntity::isEncrypted)
                .orElseThrow(() -> new RuntimeException("Document not found"));
    }
}