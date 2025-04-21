package com.mct.dms.controller;

import com.mct.dms.dto.*;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.DepartmentRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.FolderRepository;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.responseDto.DocumentResponseDto;
import com.mct.dms.responseDto.DocumentUploadResponseDto;
import com.mct.dms.services.AuditLogService;
import com.mct.dms.services.DocumentDataWithPermissionService;
import com.mct.dms.services.DocumentFileService;
import com.mct.dms.util.AESFileEncryptionUtil;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.SecretKey;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.util.*;

@RestController
@RequestMapping("/documents")
public class DocumentPermissionWithDataController {

    @Autowired
    private DocumentDataWithPermissionService documentDataWithPermissionService;


    @Autowired
    private FolderRepository folderRepository;


    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DocumentFileService fileService;

    private static final Logger log = LoggerFactory.getLogger(DocumentPermissionWithDataController.class);


    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private DepartmentRepository departmentRepository;

    @PostMapping("/save")
    public ResponseEntity<DocumentResponseDto> saveDocumentWithFileAndData(
            @ModelAttribute DocumentRequestDto documentRequestDto,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            DocumentResponseDto response = documentDataWithPermissionService.saveDocument(documentRequestDto, file);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new DocumentResponseDto("FAILURE", "Error saving document."));
        }
    }

    @GetMapping("/download")
    public ResponseEntity<String> downloadDocument(
            @RequestParam("documentId") Long documentId,
            @RequestParam("folderId") Long folderId) {
        try {
            Optional<DocumentEntity> documentOptional = documentRepository.findById(documentId);
            if (!documentOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Document not found.");
            }

            DocumentEntity document = documentOptional.get();
            Path documentPath = Paths.get(document.getFilePath());

            if (!Files.exists(documentPath)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Document file not found.");
            }

            Optional<Folder> folderOptional = folderRepository.findById(folderId);
            if (!folderOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Destination folder not found.");
            }

            Folder folder = folderOptional.get();
            Path destinationPath = Paths.get(folder.getLocalPath(), document.getFileName());

            Files.copy(documentPath, destinationPath);

            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.getFileName() + "\"");

            return ResponseEntity.ok("Document downloaded to folder successfully.");
        } catch (IOException e) {
            log.error("Error downloading document: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error downloading document.");
        }
    }

    @GetMapping("/searchByFileName")
    public ResponseEntity<List<DocumentSearchDto>> searchFilesByName(@RequestParam String searchTerm) {
        try {
            List<DocumentSearchDto> results = documentDataWithPermissionService.searchFilesByName(searchTerm);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("Error searching files by name: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }

    @PutMapping("/{documentId}/permissions")
    public ResponseEntity<String> editDocumentPermissions(
            @PathVariable Long documentId,
            @RequestBody DocumentEditPermissionDto request) {
        try {
            documentDataWithPermissionService.editDocumentPermissions(
                    documentId,
                    request.getDepartmentIds(),
                    request.getDepartmentRoles(),
                    request.getNotifyUserIds(),
                    request.getNotifyUserRoles()
            );
            return ResponseEntity.ok("Document permissions updated successfully.");
        } catch (IllegalArgumentException e) {
            log.warn("Invalid arguments for editing permissions: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            log.error("Error updating document permissions: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while updating permissions.");
        }
    }

    @PutMapping("/edit/{id}")
    public ResponseEntity<DocumentResponseDto> editDocument(
            @PathVariable Long id,
            @RequestParam String keyword,
            @RequestParam String comment,
            @RequestParam String description) {
        try {
            // Call the service to edit the document and get the response DTO
            DocumentResponseDto updatedDocument = documentDataWithPermissionService.editDocument(id,  keyword, comment, description);
            return ResponseEntity.ok(updatedDocument);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFilesWithPermissions(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam("folderId") Long folderId) {
        try {
            DocumentUploadResponseDto responses = documentDataWithPermissionService.saveFilesWithValidation(files, folderId);
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            log.error("Error uploading files with permissions: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error uploading files.");
        }
    }



    @GetMapping("/by-folder/{folderId}")
    public ResponseEntity<List<DocumentResponseDto>> getDocumentsByFolderId(@PathVariable Long folderId) {
        log.debug("Received request to get documents by folderId: {}", folderId);
        try {
            List<DocumentResponseDto> documents = documentDataWithPermissionService.getDocumentsByFolderId(folderId);
            if (documents.isEmpty()) {
                log.warn("No documents found for folderId: {}", folderId);
            }
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("Error fetching documents for folderId: {}", folderId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }

    @GetMapping("/searchByKeyword")
    public ResponseEntity<List<DocumentSearchDto>> searchDocuments(@RequestParam String keyword) {
        try {
            List<DocumentSearchDto> documents = documentDataWithPermissionService.searchDocumentsByKeyword(keyword);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("Error searching documents by keyword: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }

    @GetMapping("/searchByVersion")
    public ResponseEntity<List<DocumentSearchDto>> searchDocumentsByVersion(@RequestParam BigDecimal version) {
        try {
            List<DocumentSearchDto> documents = documentDataWithPermissionService.searchDocumentsByVersion(version);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("Error searching documents by version: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }

    @GetMapping("/searchByDaterange")
    public ResponseEntity<List<DocumentSearchDto>> searchDocumentsByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        try {
            List<DocumentSearchDto> documents = documentDataWithPermissionService.searchDocumentsByDateRange(startDate, endDate);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("Error searching documents by date range: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<InputStreamResource> getDocumentFileById(@PathVariable Long id) {
        try {
            File file = documentDataWithPermissionService.getFileByDocumentId(id);
            InputStreamResource resource = new InputStreamResource(new FileInputStream(file));
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getName());
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentLength(file.length())
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(resource);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }


    @GetMapping("/documentPermission/{documentId}")
    public ResponseEntity<List<PermissionResponseDto>> getPermissionsByDocumentId(@PathVariable Long documentId) {
        try {
            List<PermissionResponseDto> permissions = documentDataWithPermissionService.getPermissionsByDocumentId(documentId);
            return ResponseEntity.ok(permissions);
        } catch (Exception e) {
            log.error("Error fetching permissions for documentId: {}", documentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }

    @GetMapping("/{documentId}")
    public ResponseEntity<DocumentGetDto> getDocumentById(@PathVariable Long documentId) {
        try {
            DocumentGetDto document = fileService.getDocumentById(documentId);
            return ResponseEntity.ok(document);
        } catch (Exception e) {
            log.error("Error fetching document by ID: {}", documentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/user/{email}")
    public ResponseEntity<List<DocumentGetDto>> getDocumentsByUserEmail(@PathVariable String email) {
        log.info("Received request to get documents for user with email: {}", email);

        if (email == null || email.isEmpty()) {
            log.warn("Email is null or empty");
            return ResponseEntity.badRequest().build();
        }

        try {
            List<DocumentGetDto> documents = documentDataWithPermissionService.getDocumentsByUserEmail(email);
            if (documents == null || documents.isEmpty()) {
                log.info("No documents found for email: {}", email);
                return ResponseEntity.noContent().build();
            } else {
                log.info("Found {} documents for email: {}", documents.size(), email);
                return ResponseEntity.ok(documents);
            }
        } catch (Exception e) {
            log.error("An error occurred while fetching documents for email: {}", email, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/countByDepartment/{departmentId}")
    public ResponseEntity<Long> getDocumentCountByDepartment(@PathVariable Long departmentId) {
        try {
            long count = documentDataWithPermissionService.countDocumentsByDepartment(departmentId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            log.error("Error counting documents by department: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(0L);
        }
    }

    @GetMapping("/decrypt/{documentId}")
    public ResponseEntity<String> decryptDocument(@PathVariable Long documentId) {
        try {
            // Fetch document details
            Optional<DocumentEntity> documentOptional = documentRepository.findById(documentId);
            if (!documentOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Document not found");
            }

            DocumentEntity document = documentOptional.get();
            Path filePath = Paths.get(document.getFilePath());

            // Read the encrypted file
            byte[] encryptedData = Files.readAllBytes(filePath);

            // Retrieve stored encryption key from database
            String encodedKey = document.getEncryptionKey(); // Ensure this field exists in DocumentEntity
            if (encodedKey == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Encryption key not found");
            }

            SecretKey secretKey = AESFileEncryptionUtil.decodeKey(encodedKey);

            // Decrypt the file content
            byte[] decryptedData = AESFileEncryptionUtil.decryptFile(encryptedData, secretKey);

            // Overwrite the encrypted file with the decrypted content
            Files.write(filePath, decryptedData);
            document.setEncrypted(false);
            auditLogService.logAction("Document decrypted successfully","Document",documentId,getLoggedInUserEmail());

            return ResponseEntity.ok("File decrypted successfully at: " + filePath.toString());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error decrypting the file: " + e.getMessage());
        }
    }

    @Transactional
    @PostMapping("/encrypt/{documentId}")
    public ResponseEntity<String> encryptDocument(@PathVariable Long documentId) {
        try {
            // Fetch the document
            Optional<DocumentEntity> documentOptional = documentRepository.findById(documentId);
            if (!documentOptional.isPresent()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Document not found.");
            }

            DocumentEntity document = documentOptional.get();
            Path filePath = Paths.get(document.getFilePath());

            // Read file bytes
            byte[] fileBytes = Files.readAllBytes(filePath);

            // Generate encryption key
            SecretKey secretKey = AESFileEncryptionUtil.generateAESKey();

            // Encrypt file
            // Generate a random IV (Initialization Vector)
            byte[] iv = new byte[16];
            new SecureRandom().nextBytes(iv); // Generate a secure IV

            byte[] encryptedBytes = AESFileEncryptionUtil.encryptFile(fileBytes, secretKey, iv);

            // Overwrite the original file with encrypted content
            Files.write(filePath, encryptedBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            // Store the encryption key as a Base64 string in the database
            String encodedKey = AESFileEncryptionUtil.encodeKey(secretKey);
            document.setEncryptionKey(encodedKey);
            document.setEncrypted(true);
            documentRepository.save(document);
            auditLogService.logAction("Document encrypted successfully","Document",documentId,getLoggedInUserEmail());

            return ResponseEntity.ok("Document encrypted successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error encrypting document.");
        }
    }

    @GetMapping("/encryption-status/{documentId}")
    public ResponseEntity<Map<String, Object>> getEncryptionStatus(@PathVariable Long documentId) {
        try {
            boolean isEncrypted = documentDataWithPermissionService.isDocumentEncrypted(documentId);

            Map<String, Object> response = new HashMap<>();
            response.put("documentId", documentId);
            response.put("isEncrypted", isEncrypted);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error fetching encryption status: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyMap());
        }
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }

    @GetMapping("/user-access/{userId}")
    public ResponseEntity<List<DocumentResponseDto>> getDocumentsByUserAccess(@PathVariable Long userId) {
        try {
            List<DocumentResponseDto> documents = documentDataWithPermissionService.getDocumentsByUserAccess(userId);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("Error fetching documents by user access: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Collections.emptyList());
        }
    }


//    @GetMapping(value = "/{documentId}/details", produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<DocumentDetailsDto> getDocumentDetails(@PathVariable Long documentId) {
//        try {
//            DocumentDetailsDto documentDetails = documentDataWithPermissionService.getDocumentDetails(documentId);
//            return ResponseEntity.ok(documentDetails);
//        } catch (Exception e) {
//            log.error("Error fetching document details for ID: {}", documentId, e);
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
//        }
//    }


//    @GetMapping("/{documentId}/details")
//    public ResponseEntity<DocumentCompositeDto> getDocumentDetails(@PathVariable Long documentId) {
//        try {
//            DocumentCompositeDto documentDetails = documentDataWithPermissionService.getDocumentDetails(documentId);
//            return ResponseEntity.ok(documentDetails);
//        } catch (IllegalArgumentException e) {
//            return ResponseEntity.badRequest().body(null);
//        } catch (Exception e) {
//            return ResponseEntity.status(500).body(null);
//        }
//    }


    @GetMapping("/{documentId}/history")
    public ResponseEntity<DocumentHistoryDto> getFileHistory(@PathVariable Long documentId) {
        try {
            DocumentHistoryDto fileHistory = documentDataWithPermissionService.getLatestFileHistory(documentId);
            return ResponseEntity.ok(fileHistory);
        } catch (Exception e) {
            log.error("Error fetching file history for document ID: {}", documentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

//    @GetMapping("/{documentId}/details")
//    public ResponseEntity<?> getDocumentDetails(@PathVariable Long documentId) {
//        try {
//            Object response = documentDataWithPermissionService.getDocumentDetail(documentId);
//            if (response instanceof DocumentHistoryDto) {
//                return ResponseEntity.ok((DocumentHistoryDto) response);
//            } else if (response instanceof DocumentDetailsDto) {
//                return ResponseEntity.ok((DocumentDetailsDto) response);
//            } else {
//                return ResponseEntity.status(500).body("Unexpected response type");
//            }
//        } catch (IllegalArgumentException e) {
//            return ResponseEntity.badRequest().body(e.getMessage());
//        } catch (Exception e) {
//            return ResponseEntity.status(500).body("An error occurred while retrieving document details");
//        }
//    }

    @GetMapping("/{documentId}/detail")
    public ResponseEntity<DocumentUnifiedDto> getDocumentDetail(@PathVariable Long documentId) {
        try {
            DocumentUnifiedDto documentDetail = documentDataWithPermissionService.getDocumentDetail(documentId);
            return ResponseEntity.ok(documentDetail);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(null);
        }
    }
}


