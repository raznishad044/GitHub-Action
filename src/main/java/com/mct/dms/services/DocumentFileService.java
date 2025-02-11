package com.mct.dms.services;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.dto.DocumentGetDto;
import com.mct.dms.entities.Department;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.impl.EmailServiceImpl;
import com.mct.dms.repositories.DepartmentRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.PermissionRepo;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.validators.FileFormatValidator;

@Service
public class DocumentFileService {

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

    /**
     * Save multiple files with validation.
     *
     * @param files list of files to save
     * @return list of saved DocumentEntity objects
     */


    @Value("${dms.base-folder-path}")
    private String baseFolderPath;
    public List<DocumentEntity> saveFilesWithValidation(List<MultipartFile> files) {
        List<DocumentEntity> savedDocuments = new ArrayList<>();

        // Validate all files' formats and process them
        for (MultipartFile file : files) {
            // Validate file format
            if (!FileFormatValidator.isSupportedFileType(file)) {
                throw new IllegalArgumentException("File type of '" + file.getOriginalFilename() + "' is not supported.");
            }

            // Save file and add the document entity to the list
            DocumentEntity documentEntity = saveFile(file);
            savedDocuments.add(documentEntity);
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
                documentEntity.setVersion(incrementVersion(documentEntity.getVersion()));
            }
        } else {
            documentEntity.setVersion(1.0);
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

        // Save the document in the repository and return the saved document
        return documentRepository.save(documentEntity);
    }

    /**
     * Increments the version of a document.
     *
     * @param currentVersion the current version of the document
     * @return the incremented version
     */
    private Double incrementVersion(Double currentVersion) {
        BigDecimal newVersion = new BigDecimal(currentVersion).add(BigDecimal.valueOf(0.1));
        return newVersion.doubleValue();
    }

    public Optional<DocumentEntity> getById(Long id) {
        return documentRepository.findById(id);
    }

    public List<DocumentEntity> getAll() {
        return documentRepository.findAll();
    }

    public List<DocumentGetDto> getAllDocuments() {
        List<DocumentEntity> entities = documentRepository.findAll();
        //  List<User> users=userRepository.findAll();

        // Map entities to DTOs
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
            // Map notifyUserIds
//              List<Long> notifyUserIds = permissionRepos.findByDocumentId(entity.getId())
//              .stream()
//              .map(PermissionForDocument::getUser)
//              .filter(userId -> !userId.equals(entity.getAssignToOwner().getId()))
//              .collect(Collectors.toList());
// dto.setNotifyUser(notifyUserIds);

            return dto;
        }).collect(Collectors.toList());
    }

    public List<DocumentEntity> findByKeyword(String keyword) {
        return documentRepository.findByKeyword(keyword);
    }

    public void deleteById(Long id) {
        documentRepository.deleteById(id);
    }

    /**
     * Update the document details, including assigned departments, owner, and
     * notification users.
     *
     * @param id the ID of the document to update
     * @param departmentIds list of department IDs
     * @param assignToOwnerId the user ID to assign as the owner
     * @param documentEntity the updated document entity
     * @return the updated DocumentEntity
     */
    // public DocumentEntity updateDocumentDetails(Long id, List<Long> departmentIds, Long assignToOwnerId, DocumentEntity documentEntity) {
    //     // Retrieve the existing document
    //     DocumentEntity existingDocument = documentRepository.findById(id)
    //             .orElseThrow(() -> new RuntimeException("Document not found"));
    //     // Fetch departments and validate them
    //     List<Department> departments = departmentRepository.findAllById(departmentIds);
    //     if (departments.isEmpty()) {
    //         throw new IllegalArgumentException("No departments found for the provided IDs");
    //     }
    //     // Fetch the user to be assigned as owner
    //     User owner = userRepository.findById(assignToOwnerId)
    //             .orElseThrow(() -> new IllegalArgumentException("User with ID " + assignToOwnerId + " not found"));
    //     // Set the owner to the document
    //     existingDocument.setAssignToOwner(owner);
    //     // Update the document details
    //     existingDocument.setAssignToDepartments(departments);
    //     existingDocument.setKeyword(documentEntity.getKeyword());
    //     existingDocument.setComment(documentEntity.getComment());
    //     existingDocument.setDescription(documentEntity.getDescription());
    //     existingDocument.setNotifyUserIds(documentEntity.getNotifyUserIds());  // Update notification user IDs
    //     // Save the updated document
    //     DocumentEntity updatedDocument = documentRepository.save(existingDocument);
    //     // Send email notifications to users in the notifyUsers list
    //     sendNotificationEmails(updatedDocument);
    //     return updatedDocument;
    // }
    /**
     * Method to send notification emails to users listed in the document's
     * notifyUserIds field.
     *
     * @param documentEntity the updated document entity
     */
    // private void sendNotificationEmails(DocumentEntity documentEntity) {
    //     for (Long userId : documentEntity.getNotifyUserIds()) {
    //         // Fetch user email (Assuming the user repository has email information)
    //         User user = userRepository.findById(userId)
    //                 .orElseThrow(() -> new IllegalArgumentException("User with ID " + userId + " not found"));
    //         String subject = "Document created successfully: " + documentEntity.getFileName();
    //         String body = "The document " + documentEntity.getFileName() + " has been updated.\n" +
    //                       "Details:\n" + documentEntity.getDescription();
    //         emailService.sendEmail(user.getEmail(), subject, body);
    //     }
    // }
}
