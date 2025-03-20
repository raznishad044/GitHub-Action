package com.mct.dms.services;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.dto.DocumentGetDto;
import com.mct.dms.dto.DocumentRequestDto;
import com.mct.dms.dto.DocumentSearchDto;
import com.mct.dms.dto.PermissionResponseDto;
import com.mct.dms.entities.Department;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.PermissionForDocument;
import com.mct.dms.entities.Roles;
import com.mct.dms.entities.User;
import com.mct.dms.exceptions.DepartmentNotFoundException;
import com.mct.dms.exceptions.DuplicateDocumentException;
import com.mct.dms.impl.EmailServiceImpl;
import com.mct.dms.repositories.DepartmentRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.FolderRepository;
import com.mct.dms.repositories.PermissionRepo;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.responseDto.DocumentBulkUploadResponse;
import com.mct.dms.responseDto.DocumentResponseDto;
import com.mct.dms.util.AESFileEncryptionUtil;
import com.mct.dms.validators.FileFormatValidator;

import jakarta.transaction.Transactional;


@Service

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

    @Autowired
    private PermissionRepo permissionRepo;


    @Value("${files.storage}") // Base folder path from application.properties
    private String baseFolderPath;

    @Value("${dms.base-downloaded-file-path}")
    private String baseDownloadedFilePath;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;  // Inject RedisTemplate for cache

    @Autowired
    private FolderRepository folderRepository;

    private void assignPermissions(DocumentEntity savedDocument, User owner, DocumentRequestDto documentRequestDto) {
        // Retrieve department IDs and roles from the document request DTO
        List<Long> departmentIds = savedDocument.getAssignToDepartments().stream()
                .map(Department::getId)
                .collect(Collectors.toList());

        List<String> departmentRoles = documentRequestDto.getDepartmentRoles(); // Ensure this field exists

        // Retrieve notified user IDs and roles from the document request DTO
        List<Long> notifiedUserIds = savedDocument.getNotifyUserIds();
        List<String> notifiedUserRoles = documentRequestDto.getNotifiedUserRoles(); // Ensure this field exists

        permissionForDocumentService.createPermission(savedDocument, null, owner, "ADMIN");


        for (Long departmentId : departmentIds) {
            Department department = departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new DepartmentNotFoundException("Department not found: " + departmentId));

            // Fetch all users belonging to the department
            List<User> usersInDepartment = userRepository.findByDepartmentId(departmentId);
            log.info("Users found in department {}:{}", department.getId(), usersInDepartment.size());

            // Validate departmentRoles alignment
            int roleIndex = departmentIds.indexOf(departmentId);
            if (roleIndex < 0 || roleIndex >= departmentRoles.size()) {
                throw new IllegalStateException("Mismatch between department IDs and roles.");
            }

            String departmentRole = departmentRoles.get(departmentIds.indexOf(departmentId));

            for (User user : usersInDepartment) {

                if (notifiedUserIds.contains(user.getId())) {

                    int notifyRoleIndex = notifiedUserIds.indexOf(user.getId());
                    String userRole = notifiedUserRoles.get(notifyRoleIndex);
                    permissionForDocumentService.createPermission(savedDocument, null, user, userRole);

                } else {

                    permissionForDocumentService.createPermission(savedDocument, department, user, departmentRole);

                }

                // Cache the permission in Redis
//                String permissionKey = "permission:" + savedDocument.getId() + ":" + user.getId();
//                redisTemplate.opsForValue().set(permissionKey, departmentRole);

                //  log.info("Cached permission for user {} in department {}: {}", user.getId(), department.getId(), departmentRole);
            }
        }
    }


    private void assignPermissionToUser(DocumentEntity document, User user, String role) {
        // Create PermissionForDocument and set its properties
        PermissionForDocument permission = new PermissionForDocument();
        permission.setDocument(document);
        permission.setUser(user);
        permission.setRoles(Roles.fromString(role));  // Set the enum value

        // Save or update the permission in the database
        permissionRepo.save(permission);
    }

//    @Transactional
//    public DocumentResponseDto saveDocument(DocumentRequestDto documentRequestDto, MultipartFile file) {
//        // Validate file format
//        if (!fileFormatValidator.isSupportedFileType(file)) {
//            throw new IllegalArgumentException("Unsupported file type: " + file.getOriginalFilename());
//        }
//
//        String fileName = file.getOriginalFilename();
//        String folderPath = getFolderPathById(documentRequestDto.getFolderId());
//
//        // Check if the file already exists in the repository
//        if (documentRepository.existsByFileNameAndFilePathAndCreatedBy(fileName, folderPath, getLoggedInUsername())) {
//            log.warn("File with name '{}' already exists in folder '{}'. Skipping upload.", fileName, folderPath);
//            throw new DuplicateDocumentException("Document with the same name already exists in the specified folder.");
//        }
//
//        DocumentEntity documentEntity = new DocumentEntity();
//        documentEntity.setVersion(BigDecimal.valueOf(1.0));
//
//        // Get the current logged-in user's username
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        String loggedInUsername = authentication.getName();
//
//        // Set document details
//        documentEntity.setCreatedBy(loggedInUsername);
//        documentEntity.setFileName(fileName);
//        documentEntity.setCreatedDate(new Date());
//        documentEntity.setFileName(file.getOriginalFilename());
//        documentEntity.setKeyword(documentRequestDto.getKeyword());
//        documentEntity.setComment(documentRequestDto.getComment());
//        documentEntity.setDescription(documentRequestDto.getDescription());
//
//        Folder folder = folderRepository.findById(documentRequestDto.getFolderId())
//                .orElseThrow(() -> new FoldernotFoundException("Folder not found with ID: " + documentRequestDto.getFolderId()));
//        documentEntity.setFolder(folder);
//
//        List<Department> departments = departmentRepository.findAllById(documentRequestDto.getAssignToDepartmentIds());
//        if (departments.isEmpty()) {
//            throw new DepartmentNotFoundException("No departments found for the provided IDs.");
//        }
//        documentEntity.setAssignToDepartments(departments);
//
//        // Assign owner
//        User owner = userRepository.findById(Math.toIntExact(documentRequestDto.getAssignToOwnerId()))
//                .orElseThrow(() -> new IllegalArgumentException("Owner not found: " + documentRequestDto.getAssignToOwnerId()));
//        documentEntity.setAssignToOwner(owner);
//        documentEntity.setNotifyUserIds(documentRequestDto.getNotifyUsers());
//
//        // Save file content
//        try {
//            String folderPaths = getFolderPathById(documentRequestDto.getFolderId());
//            Path filePath = Paths.get(folderPath, file.getOriginalFilename());
//            Files.createDirectories(filePath.getParent());
//            Files.write(filePath, file.getBytes());
//            documentEntity.setFilePath(filePath.toString());
//        } catch (IOException e) {
//            throw new RuntimeException("Failed to save file: " + file.getOriginalFilename(), e);
//        }
//
//        // Save document and permissions
//        DocumentEntity savedDocument = documentRepository.save(documentEntity);
//        assignPermissions(savedDocument, owner, documentRequestDto);
//
//        auditLogService.logAction("New document uploaded", "Document", savedDocument.getId(), savedDocument.getCreatedBy());
//        // Send notifications
//        sendNotificationEmails(savedDocument);
//
//        return new DocumentResponseDto(
//                savedDocument.getId(),
//                savedDocument.getFileName(),
//                savedDocument.getFilePath(),
//                savedDocument.getCreatedBy(),
//                savedDocument.getCreatedDate(),
//                savedDocument.getVersion(),
//                "SUCCESS",
//                "Document saved successfully."
//        );
//    }

@Transactional
public DocumentResponseDto saveDocument(DocumentRequestDto documentRequestDto, MultipartFile file) {
    try {
        String createdBy = getLoggedInUsername();
        LocalDate createdDate = LocalDate.now();
        BigDecimal version = BigDecimal.valueOf(1.0);

        // Generate a unique file name and path
        String uniqueFileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(baseFolderPath, uniqueFileName);

        // Encrypt the file and save
        SecretKey secretKey = AESFileEncryptionUtil.generateAESKey();
        byte[] encryptedBytes = encryptAndSaveFile(file, secretKey, filePath.toString());

        // Store the encryption key as a Base64 string
        String encodedKey = AESFileEncryptionUtil.encodeKey(secretKey);

        // Create and populate the DocumentEntity
        DocumentEntity documentEntity = new DocumentEntity();
        documentEntity.setFileName(file.getOriginalFilename());
        documentEntity.setFilePath(filePath.toString());
        documentEntity.setCreatedBy(createdBy);
        documentEntity.setCreatedDate(new Date());
        documentEntity.setVersion(version);
        documentEntity.setKeyword(documentRequestDto.getKeyword());
        documentEntity.setDescription(documentRequestDto.getDescription());
        documentEntity.setEncryptionKey(encodedKey);
        documentEntity.setEncrypted(true);
        
        documentEntity.setNotifyUserIds(documentRequestDto.getNotifyUsers());

        // Handle folder association
        if (documentRequestDto.getFolderId() != null) {
            Folder folder = folderRepository.findById(documentRequestDto.getFolderId())
                    .orElseThrow(() -> new RuntimeException("Folder not found"));
            documentEntity.setFolder(folder);
        }

        // Handle department assignment safely
        List<Department> departments = Optional.ofNullable(documentRequestDto.getAssignToDepartmentIds())
                .orElse(Collections.emptyList())
                .stream()
                .map(departmentRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
        documentEntity.setAssignToDepartments(departments);

        // Handle owner assignment with fallback
        User owner = null;
        if (documentRequestDto.getAssignToOwnerId() != null) {
            owner = userRepository.findById(Math.toIntExact(documentRequestDto.getAssignToOwnerId())).orElse(null);
        }
        if (owner == null) {
            owner = userRepository.findByEmail("defaultUser").orElseThrow(() ->
                    new RuntimeException("Default user not found"));
        }
        documentEntity.setAssignToOwner(owner);

        // Save the document entity
        DocumentEntity savedDocument = documentRepository.save(documentEntity);

        // Assign permissions
        assignPermissions(savedDocument, owner, documentRequestDto);

        // Log the action
        auditLogService.logAction("Document uploaded", "Document", savedDocument.getId(), createdBy);

        // Return a response DTO
        return new DocumentResponseDto(
                savedDocument.getId(),
                savedDocument.getFileName(),
                savedDocument.getFilePath(),
                savedDocument.getCreatedBy(),
                savedDocument.getCreatedDate(),
                savedDocument.getVersion(),
                "SUCCESS",
                "Document saved successfully."
        );
    } catch (Exception e) {
        log.error("Error saving document", e);
        throw new RuntimeException("Error saving document.", e);
    }
}


    private byte[] encryptAndSaveFile(MultipartFile file, SecretKey secretKey, String filePath) throws Exception {
        byte[] fileBytes = file.getBytes();
        byte[] encryptedBytes = AESFileEncryptionUtil.encryptFile(fileBytes, secretKey);

        // Save encrypted file
        File destinationFile = new File(filePath);
        try (FileOutputStream fos = new FileOutputStream(destinationFile)) {
            fos.write(encryptedBytes);
        }

        return encryptedBytes;
    }

//    private boolean isDocumentUnique(String name, String folderPath) {
//        return !documentRepository.findByNameAndFolderPath(name, folderPath).isPresent();
//    }


    private String getFolderPathById(Long folderId) {
        if (folderId == null) {
            throw new IllegalArgumentException("Folder ID must be provided");
        }
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("Folder not found with ID: " + folderId));
        return folder.getLocalPath(); // Assuming Folder entity has a getLocalPath() method
    }


    private static String getFileExtension(String fileName) {
        int index = fileName.lastIndexOf(".");
        return (index > 0) ? fileName.substring(index).toLowerCase() : "";
    }

    private void incrementVersion(DocumentEntity documentEntity) {
        BigDecimal currentVersion = documentEntity.getVersion();
        BigDecimal increment = BigDecimal.valueOf(0.1);
        documentEntity.setVersion(currentVersion.add(increment));
    }

    private String getLoggedInUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    private void sendNotificationEmails(DocumentEntity documentEntity) {
        // Hardcoded sender name
        String senderName = "DMS"; // Replace "Admin" with your desired hardcoded name

        for (Long userId : documentEntity.getNotifyUserIds()) {
            User user = userRepository.findById(Math.toIntExact(userId))
                    .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

            String emailSubject = "Document Updated: " + documentEntity.getFileName();
            String emailBody = String.format(
                    "Hello %s,\n\nThe document \"%s\" has been updated by %s.\n\nDetails:\n%s\n\nThank you.",
                    user.getFullName(), // Assuming `getFirstName()` exists in the User entity
                    documentEntity.getFileName(),
                    senderName, // Use the hardcoded name here
                    documentEntity.getDescription()
            );

            emailService.sendEmail(user.getEmail(), emailSubject, emailBody);
        }
    }

    public String downloadFile(Long documentId) throws IOException {
        Optional<DocumentEntity> documentOptional = documentRepository.findById(documentId);

        if (documentOptional.isPresent()) {
            DocumentEntity document = documentOptional.get();
            String filePath = document.getFilePath(); // Use the file path stored in the entity

            if (filePath == null || filePath.isEmpty()) {
                throw new IOException("File path is empty or not found.");
            }

            String loggedInUserEmail = getLoggedInUserEmail();
            document.setDownloadedBy(loggedInUserEmail);

            // Save the updated document entity
            documentRepository.save(document);
            File originalFile = new File(filePath);
            if (!originalFile.exists()) {
                throw new IOException("File not found at path: " + filePath);
            }

            // Define the new download path
            Path downloadDirectory = Paths.get(baseDownloadedFilePath);
            if (!Files.exists(downloadDirectory)) {
                Files.createDirectories(downloadDirectory);
            }

            // Define the new file path in the download directory
            Path newFilePath = downloadDirectory.resolve(originalFile.getName());
            Files.copy(originalFile.toPath(), newFilePath);

            auditLogService.logAction("Downloaded file", "Document", documentId, loggedInUserEmail);

            return newFilePath.toString();
        } else {
            throw new IOException("Document not found with ID: " + documentId);
        }
    }


    public void editDocumentPermissions(
            Long documentId,
            List<Long> departmentIds,
            List<String> departmentRoles,
            List<Long> notifyUserIds,
            List<String> notifyUserRoles) {

        // Fetch the document from the database
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

        // Validate the number of roles matches the number of department and notify user IDs
        int totalDepartments = departmentIds.size();
        int totalNotifyUsers = notifyUserIds.size();
        int totalRoles = departmentRoles.size() + notifyUserRoles.size();

        if (totalRoles != (totalDepartments + totalNotifyUsers)) {
            throw new IllegalArgumentException("The number of roles must match the number of departments and notify users.");
        }

        // Get the logged-in user's email
        String loggedInUserEmail = getLoggedInUserEmail();

        // Update permissions for departments
        for (int i = 0; i < departmentIds.size(); i++) {
            Long departmentId = departmentIds.get(i);
            String role = departmentRoles.get(i);

            Department department = departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new IllegalArgumentException("Department not found with ID: " + departmentId));

            updatePermission(document, department, null, role, loggedInUserEmail);
        }

        // Update permissions for notify users
        for (int i = 0; i < notifyUserIds.size(); i++) {
            Long userId = notifyUserIds.get(i);
            String role = notifyUserRoles.get(i);

            User user = userRepository.findById(Math.toIntExact(userId))
                    .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

            updatePermission(document, null, user, role, loggedInUserEmail);
        }
        // Log the permission change
        auditLogService.logAction("Updated permissions", "Document", documentId, loggedInUserEmail);
    }


    private void updatePermission(DocumentEntity document, Department department, User user, String role, String modifiedBy) {
        // Convert the String role to the Roles enum
        Roles roleEnum = Roles.fromString(role);

        // Create PermissionForDocument and set its properties
        PermissionForDocument permission = new PermissionForDocument();
        permission.setDocument(document);
        permission.setDepartment(department);
        permission.setUser(user);
        permission.setRoles(roleEnum);// Set the enum value

        permission.setModifiedBy(modifiedBy);
        // Save or update the permission in the database
        permissionRepo.save(permission);
    }

    public DocumentResponseDto editDocument(Long id, String keyword, String comment, String description) {
        DocumentEntity document = documentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Document not found with ID: " + id));

        String loggedInUserEmail = getLoggedInUserEmail();
        document.setKeyword(keyword);
        document.setComment(comment);
        document.setDescription(description);
        document.setLastModifiedBy(loggedInUserEmail);
        document.setModifiedDate(new Date());


        // Save the updated document
        DocumentEntity updatedDocument = documentRepository.save(document);

        // Log the modification action
        auditLogService.logAction("Document modified", "Document", updatedDocument.getId(), updatedDocument.getLastModifiedBy());

        // Convert the updated document entity to a DocumentResponseDto
        return new DocumentResponseDto(
                updatedDocument.getId(),
                updatedDocument.getFileName(),
                updatedDocument.getFilePath(),
                updatedDocument.getCreatedBy(),
                updatedDocument.getCreatedDate(),
                updatedDocument.getVersion(),
                "SUCCESS",
                "Document updated successfully."
        );
    }

//    public List<DocumentBulkUploadResponse> saveFilesWithValidation(List<MultipartFile> files, Long folderId) {
//        List<DocumentBulkUploadResponse> responseDtos = new ArrayList<>();
//
//        for (MultipartFile file : files) {
//            try {
//                log.info("Validating file: {}", file.getOriginalFilename());
//                if (!fileFormatValidator.isSupportedFileType(file)) {
//                    throw new IllegalArgumentException("File type of '" + file.getOriginalFilename() + "' is not supported.");
//                }
//
//                DocumentResponseDto documentResponseDto = saveFile(file, folderId);
//                log.info("Document saved with ID: {}", documentResponseDto.getId());
//                // Create a successful response DTO
//                DocumentBulkUploadResponse responseDto = new DocumentBulkUploadResponse(
//                        documentResponseDto.getId(),
//                        documentResponseDto.getFileName(),
//                        documentResponseDto.getFilePath(),
//                        documentResponseDto.getCreatedBy(),
//                        documentResponseDto.getCreatedDate(),
//                        documentResponseDto.getVersion(),
//                        "SUCCESS",
//                        "Document uploaded successfully."
//                );
//                responseDtos.add(responseDto);
//
//            } catch (DuplicateDocumentException e) {
//                log.error("Duplicate document error for file '{}': {}", file.getOriginalFilename(), e.getMessage());
//                throw e; // Let the global exception handler handle this
//
//            }
//        }
//
//        return responseDtos;
//    }

//    public List<DocumentBulkUploadResponse> saveFilesWithValidation(List<MultipartFile> files, Long folderId) {
//        List<DocumentBulkUploadResponse> responses = new ArrayList<>();
//        Optional<Folder> folderOptional = folderRepository.findById(folderId);
//
//        if (!folderOptional.isPresent()) {
//            log.error("Folder not found with ID: " + folderId);
//            return responses;
//        }
//
//        Folder folder = folderOptional.get();
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        String username = auth.getName();
//        Optional<User> userOptional = userRepository.findByUsername(username);
//
//        if (!userOptional.isPresent()) {
//            log.error("User not found: " + username);
//            return responses;
//        }
//
//        User user = userOptional.get();
//
//        for (MultipartFile file : files) {
//            try {
//                // Validate file format
//                if (!FileFormatValidator.isSupportedFileType(file)) {
//                    log.warn("Invalid file format: " + file.getOriginalFilename());
//                    responses.add(new DocumentBulkUploadResponse(file.getOriginalFilename(), false, "Invalid file format"));
//                    continue;
//                }
//
//                // Define the target path in the base directory
//                Path targetPath = Paths.get(baseFolderPath, file.getOriginalFilename());
//
//                // Save the file to the base directory
//                Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
//
//                // Create and save the document entity
//                DocumentEntity document = new DocumentEntity();
//                document.setFileName(file.getOriginalFilename());
//                document.setFilePath(targetPath.toString());
//                document.setUser(user);
//                document.setUploadDate(new Date());
//                document.setFolder(folder);
//
//                documentRepository.save(document);
//
//                // Handle permissions
//                PermissionForDocument permission = new PermissionForDocument();
//                permission.setDocument(document);
//                permission.setUser(user);
//                permissionRepo.save(permission);
//
//                responses.add(new DocumentBulkUploadResponse(file.getOriginalFilename(), true, "File uploaded successfully"));
//                log.info("File saved successfully: " + file.getOriginalFilename());
//
//            } catch (IOException e) {
//                log.error("Error saving file: " + file.getOriginalFilename(), e);
//                responses.add(new DocumentBulkUploadResponse(file.getOriginalFilename(), false, "Error saving file"));
//            }
//        }
//
//        return responses;
//    }


//    public List<DocumentBulkUploadResponse> saveFilesWithValidation(List<MultipartFile> files, Long folderId) {
//        List<DocumentBulkUploadResponse> responses = new ArrayList<>();
//
//        // Check if the folder exists
//        Optional<Folder> folderOptional = folderRepository.findById(folderId);
//        if (!folderOptional.isPresent()) {
//            log.error("Folder not found with ID: " + folderId);
//            return responses;
//        }
//        Folder folder = folderOptional.get();
//
//        // Get the logged-in user's details
//        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//        String email = auth.getName();
//        Optional<User> userOptional = userRepository.findByEmail(email);
//
//        if (!userOptional.isPresent()) {
//            log.error("User not found: " + email);
//            return responses;
//        }
//
//        User user = userOptional.get();
////         Roles role = user.getRole(); // Assuming User has a getRole() method
//
//        for (MultipartFile file : files) {
//            try {
//                // Validate file format
//                if (!FileFormatValidator.isSupportedFileType(file)) {
//                    log.warn("Invalid file format: " + file.getOriginalFilename());
//                    responses.add(new DocumentBulkUploadResponse(file.getOriginalFilename(), false, "Invalid file format"));
//                    continue;
//                }
//
//                // Define the target path in the base directory
//                Path targetPath = Paths.get(baseFolderPath, file.getOriginalFilename());
//
//                // Save the file to the base directory
//                Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
//
//                // Create and save the document entity
//                DocumentEntity document = new DocumentEntity();
//                document.setFileName(file.getOriginalFilename());
//                document.setFilePath(targetPath.toString());
//                document.setUser(user);
//                document.setUploadDate(new Date());
//                document.setFolder(folder);
//                documentRepository.save(document);
//
//                // Handle permissions
//                PermissionForDocument permission = new PermissionForDocument();
//                permission.setDocument(document);
//                permission.setUser(user);
////                permission.setRoles(role); // Set role if available
//                permissionRepo.save(permission);
//
//                responses.add(new DocumentBulkUploadResponse(file.getOriginalFilename(), true, "File uploaded successfully"));
//                log.info("File saved successfully: " + file.getOriginalFilename());
//
//            } catch (IOException e) {
//                log.error("Error saving file: " + file.getOriginalFilename(), e);
//                responses.add(new DocumentBulkUploadResponse(file.getOriginalFilename(), false, "Error saving file"));
//            }
//        }
//
//        return responses;
//    }


public List<DocumentBulkUploadResponse> saveFilesWithValidation(List<MultipartFile> files, Long folderId) {
    List<DocumentBulkUploadResponse> responses = new ArrayList<>();

    // Check if the folder exists
    Optional<Folder> folderOptional = folderRepository.findById(folderId);
    if (!folderOptional.isPresent()) {
        log.error("Folder not found with ID: " + folderId);
        return responses;
    }
    Folder folder = folderOptional.get();

    log.info("Received folderId: " + folderId);
    log.info("Checking authentication...");

    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    String email = auth.getName();
    Optional<User> userOptional = userRepository.findByEmail(email);

    if (!userOptional.isPresent()) {
        log.error("User not found: " + email);
        return responses;
    }

    User user = userOptional.get();

    for (MultipartFile file : files) {
        try {
            // Validate file format
            if (!FileFormatValidator.isSupportedFileType(file)) {
                log.warn("Invalid file format: " + file.getOriginalFilename());
                responses.add(new DocumentBulkUploadResponse(file.getOriginalFilename(), false, "Invalid file format"));
                continue;
            }

            // Define the target path in the base directory
            Path targetPath = Paths.get(baseFolderPath, file.getOriginalFilename());

            // Ensure the directory exists
            Files.createDirectories(targetPath.getParent());

            // Generate AES Secret Key (but store it securely)
            SecretKey secretKey = AESFileEncryptionUtil.generateAESKey();
            String encodedKey = AESFileEncryptionUtil.encodeKey(secretKey); // Storeable key

            // Encrypt the file
            byte[] encryptedBytes = AESFileEncryptionUtil.encryptFile(file.getBytes(), secretKey);

            // Save encrypted file
            Files.write(targetPath, encryptedBytes);
            log.info("Encrypted file saved: " + file.getOriginalFilename());

            // Create and save the document entity
            DocumentEntity document = new DocumentEntity();
            document.setFileName(file.getOriginalFilename());
            document.setFilePath(targetPath.toString());
            document.setUser(user);
            document.setUploadDate(new Date());
            document.setVersion(BigDecimal.valueOf(1.0));
            document.setCreatedBy(user.getEmail());
            document.setCreatedDate(new Date());
            document.setFolder(folder);
            document.setEncryptionKey(encodedKey); // Save encrypted key
            document.setEncrypted(true);
            documentRepository.save(document);

            responses.add(new DocumentBulkUploadResponse(file.getOriginalFilename(), true, "File uploaded and encrypted successfully"));
            log.info("File encrypted and saved successfully: " + file.getOriginalFilename());

        } catch (IOException e) {
            log.error("Error saving file: " + file.getOriginalFilename(), e);
            responses.add(new DocumentBulkUploadResponse(file.getOriginalFilename(), false, "Error saving file"));
        } catch (Exception e) {
            log.error("Error encrypting/saving file: " + file.getOriginalFilename(), e);
            responses.add(new DocumentBulkUploadResponse(file.getOriginalFilename(), false, "Encryption failed"));
        }
    }
    log.info("Responses: {}", responses);
    return responses;
}

@Transactional
    public DocumentResponseDto saveFile(MultipartFile file, Long folderId) {
        log.info("Starting to save file: {}", file.getOriginalFilename());

        if (!fileFormatValidator.isSupportedFileType(file)) {
            throw new IllegalArgumentException("File type is not supported.");
        }

        String fileName = file.getOriginalFilename();
        String folderPath = getFolderPathById(folderId);

        // Check if the file already exists in the repository
        if (documentRepository.existsByFileNameAndFilePathAndCreatedBy(fileName, folderPath, getLoggedInUsername())) {
            log.warn("File with name '{}' already exists in folder '{}'. Skipping upload.", fileName, folderPath);
            throw new DuplicateDocumentException("Document with the same name already exists in the specified folder.");
        }

        DocumentEntity documentEntity = new DocumentEntity();
        documentEntity.setVersion(BigDecimal.valueOf(1.0));

        // Get the current logged-in user's username
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loggedInUsername = authentication.getName();

        // Set document details
        documentEntity.setCreatedBy(loggedInUsername);
        documentEntity.setFileName(fileName);
        documentEntity.setCreatedDate(new Date());

        // Retrieve and set the folder
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("Folder not found with ID: " + folderId));
        documentEntity.setFolder(folder);

        try {
            Path directoryPath = Paths.get(baseFolderPath);
            if (!Files.exists(directoryPath)) {
                Files.createDirectories(directoryPath);
            }

            Path fullFilePath = Paths.get(folderPath, fileName);
            Files.createDirectories(fullFilePath.getParent());
            Files.write(fullFilePath, file.getBytes());

            documentEntity.setFilePath(fullFilePath.toString());

            // Save document and permissions
            DocumentEntity savedDocument = documentRepository.save(documentEntity);

            return new DocumentResponseDto(
                    savedDocument.getId(),
                    savedDocument.getFileName(),
                    savedDocument.getFilePath(),
                    savedDocument.getCreatedBy(),
                    savedDocument.getCreatedDate(),
                    savedDocument.getVersion(),
                    "SUCCESS",
                    "Document uploaded successfully."
            );
        } catch (DataIntegrityViolationException e) {
            log.error("Duplicate document error: {}", e.getMessage());
            throw new DuplicateDocumentException("Document with the same name already exists in the specified folder.");
        } catch (Exception e) {
            log.error("Failed to upload file '{}': {}", file.getOriginalFilename(), e.getMessage());
            throw new RuntimeException("Failed to upload file: " + file.getOriginalFilename(), e);
        }
    }

    private Double incrementVersion(Double currentVersion) {
        BigDecimal newVersion = new BigDecimal(currentVersion).add(BigDecimal.valueOf(0.1));
        return newVersion.doubleValue();
    }

    public String getFilePathByDocumentId(Long documentId) {
        return documentRepository.findById(documentId)
                .map(document -> document.getFilePath())
                .orElseThrow(() -> new IllegalArgumentException("Document ID not found: " + documentId));
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + username));
        return user.getEmail();
    }

    public List<DocumentResponseDto> getDocumentsByFolderId(Long folderId) {
        log.debug("Fetching documents for folderId: {}", folderId);
        List<DocumentEntity> documents = documentRepository.findByFolderId(folderId);
        if (documents.isEmpty()) {
            log.warn("No documents found for folderId: {}", folderId);
        }
        return documents.stream()
                .map(document -> new DocumentResponseDto(
                        document.getId(),
                        document.getFileName(),
                        document.getFilePath(),
                        document.getCreatedBy(),
                        document.getCreatedDate(),
                        document.getVersion(),
                        "SUCCESS",
                        "Document retrieved successfully."
                ))
                .collect(Collectors.toList());
    }

    public Optional<DocumentEntity> getDocumentById(Long id) {
        return documentRepository.findById(id);
    }

    public List<DocumentSearchDto> searchFilesByName(String searchTerm) {
        return documentRepository.searchFilesByName(searchTerm);
    }

    public List<DocumentSearchDto> searchDocumentsByKeyword(String keyword) {
        return documentRepository.findByKeywordContainingIgnoreCase(keyword);
    }

    public List<DocumentSearchDto> searchDocumentsByVersion(BigDecimal version) {
        return documentRepository.findByVersion(version);
    }

    public List<DocumentSearchDto> searchDocumentsByDateRange(Date startDate, Date endDate) {
        return documentRepository.findDocumentsByCreatedDateBetween(startDate, endDate);
    }

    public File getFileByDocumentId(Long documentId) {
        Optional<DocumentEntity> documentOptional = documentRepository.findById(documentId);

        if (documentOptional.isPresent()) {
            DocumentEntity document = documentOptional.get();
            String filePath = document.getFilePath();

            if (filePath == null || filePath.isEmpty()) {
                throw new IllegalArgumentException("File path is empty or not found.");
            }

            File file = new File(filePath);
            if (!file.exists()) {
                throw new IllegalArgumentException("File not found at path: " + filePath);
            }

            return file;
        } else {
            throw new IllegalArgumentException("Document not found with ID: " + documentId);
        }
    }

    public List<PermissionResponseDto> getPermissionsByDocumentId(Long documentId) {
        List<PermissionForDocument> permissions = permissionRepo.findByDocumentId(documentId);
        return permissions.stream().map(permission -> {
            PermissionResponseDto dto = new PermissionResponseDto();
            dto.setId(permission.getId());
            dto.setDocumentName(permission.getDocument().getFileName());
            dto.setUserId(permission.getUser() != null ? permission.getUser().getId() : null);
            dto.setUserName(permission.getUser() != null ? permission.getUser().getFullName() : null);
            dto.setEmail(permission.getUser() != null ? permission.getUser().getEmail() : null);
            dto.setDepartmentName(permission.getDepartment() != null ? permission.getDepartment().getDepartmentName() : null);
            dto.setRole(permission.getRoles());
            dto.setCanRead(permission.getCanRead());
            dto.setCanWrite(permission.getCanWrite());
            dto.setCanEdit(permission.getCanEdit());
            dto.setCanDownload(permission.getCanDownload());
            dto.setCanDelete(permission.getCanDelete());
            return dto;
        }).collect(Collectors.toList());
    }

//    public List<DocumentGetDto> getDocumentsByUserEmail(String email) {
//        log.info("Entering getDocumentsByUserEmail with email: {}", email);
//        List<DocumentEntity> documents = documentRepository.findByCreatedBy(email);
//        return documents.stream()
//                .map(this::convertToDocumentGetDto)
//                .collect(Collectors.toList());
//    }

    public List<DocumentGetDto> getDocumentsByUserEmail(String email) {
        log.info("Entering getDocumentsByUserEmail with email: {}", email);

        if (email == null || email.isEmpty()) {
            log.warn("Email is null or empty");
            return Collections.emptyList();
        }

        List<DocumentGetDto> documentDtos = new ArrayList<>();
        try {
            List<DocumentEntity> documents = documentRepository.findByCreatedBy(email);
            if (documents == null || documents.isEmpty()) {
                log.info("No documents found for email: {}", email);
            } else {
                log.info("Found {} documents for email: {}", documents.size(), email);
                for (DocumentEntity document : documents) {
                    DocumentGetDto dto = convertToDocumentGetDto(document);
                    documentDtos.add(dto);
                }
            }
        } catch (Exception e) {
            log.error("An error occurred while fetching documents for email: {}", email, e);
        }

        log.info("Exiting getDocumentsByUserEmail");
        return documentDtos;
    }

    public DocumentGetDto convertToDocumentGetDto(DocumentEntity document) {
        return new DocumentGetDto(
                document.getId(),
                document.getFileName(),
                document.getAssignToDepartments().stream().map(Department::getId).collect(Collectors.toList()),
                document.getCreatedBy(),
                document.getCreatedDate(),
                document.getAssignToOwner() != null ? document.getAssignToOwner().getId() : null,
                document.getKeyword(),
                document.getDescription(),
                document.getVersion(),
                document.getComment(),
                document.getNotifyUserIds(),
                document.getFilePath(),
                document.getModifiedDate(),
                document.getFolder() != null ? document.getFolder().getId() : null
        );
    }

    public long countDocumentsByDepartment(Long departmentId) {
        log.info("Counting documents for department ID: {}", departmentId);
        long documentCount = documentRepository.countDocumentsByDepartmentId(departmentId);
        log.info("Department ID: {} has {} documents", departmentId, documentCount);
        return documentCount;
    }



    public Optional<DocumentEntity> findById(Long documentId) {
        return documentRepository.findById(documentId);
    }

    public boolean isDocumentEncrypted(Long documentId) {
        return documentRepository.findById(documentId)
                .map(DocumentEntity::isEncrypted)
                .orElseThrow(() -> new RuntimeException("Document not found"));
    }

    public List<DocumentResponseDto> getDocumentsByUserAccess(Long userId) { 
        // Step 1: Fetch the user's email using userId
        Optional<User> userOptional = userRepository.findById(Math.toIntExact(userId));
    
        if (!userOptional.isPresent()) {
            throw new RuntimeException("User not found with ID: " + userId);
        }
    
        User user = userOptional.get(); 
        String userEmail = user.getEmail(); 
    
        // Step 3: Get all document IDs where the user has permissions
        List<PermissionForDocument> userPermissions = permissionRepo.findByUserId(userId);
        List<Long> permittedDocumentIds = userPermissions.stream()
                .map(permission -> permission.getDocument().getId())
                .collect(Collectors.toList());
    
        // Step 4: Fetch documents where the user has permissions
        List<DocumentEntity> permittedDocuments = documentRepository.findActiveDocuments(permittedDocumentIds);
    
        // Step 5: Convert to DTOs
        return permittedDocuments.stream().map(document -> new DocumentResponseDto(
                document.getId(),
                document.getFileName(),
                document.getFilePath(),
                document.getCreatedBy(),
                document.getCreatedDate(),
                document.getVersion(),
                "SUCCESS",
                "Document fetched successfully."
        )).collect(Collectors.toList());
    }
    


    
}