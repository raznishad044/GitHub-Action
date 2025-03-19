package com.mct.dms.controller;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;
import java.util.stream.Collectors;

import com.mct.dms.dto.*;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.Folder;
import com.mct.dms.repositories.DepartmentRepository;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.FolderRepository;
import com.mct.dms.responseDto.DocumentBulkUploadResponse;
import com.mct.dms.responseDto.DocumentResponseDto;
import com.mct.dms.services.DocumentDataWithPermissionService;
import com.mct.dms.services.DocumentFileService;
import com.mct.dms.util.AESFileEncryptionUtil;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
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

@Slf4j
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






    @Autowired
    private DepartmentRepository departmentRepository;
//    @PostMapping("/save")
//    public ResponseEntity<DocumentResponseDto> saveDocumentWithFileAndData(
//            @RequestParam("assignToDepartmentIds") List<Long> assignToDepartmentIds,
//            @RequestParam("assignToOwnerId") Long assignToOwnerId,
//            @RequestParam("keyword") String keyword,
//            @RequestParam("comment") String comment,
//            @RequestParam("notifyUsers") List<Long> notifyUsers,
//            @RequestParam("file") MultipartFile file,
//            @RequestParam("description") String description,
//            @RequestParam("departmentRoles") List<String> departmentRoles,
//            @RequestParam("notifiedUserRoles") List<String> notifiedUserRoles,
//            @RequestParam("folderId") Long folderId
//    ) {
//
//        log.debug("Received assignToDepartmentIds: {}", assignToDepartmentIds);
//        log.debug("Received assignToOwnerId: {}", assignToOwnerId);
//        log.debug("Received notifyUsers: {}", notifyUsers);
//        try {
//
//            // Automatically set the fields
//            String createdBy = getLoggedInUsername(); // Get the current logged-in user
//            LocalDate createdDate = LocalDate.now(); // Set current date
//            Double version = 1.0; // Set initial version for new documents
//
//            // Create the DTO and set values from user input
//            DocumentRequestDto documentRequestDto = new DocumentRequestDto();
//            documentRequestDto.setId(null); // Create a new document, so id is null
//            documentRequestDto.setAssignToDepartmentIds(assignToDepartmentIds);
//            documentRequestDto.setCreatedBy(createdBy);
//            documentRequestDto.setCreatedDate(java.sql.Date.valueOf(createdDate)); // Convert LocalDate to Date
//            documentRequestDto.setAssignToOwnerId(assignToOwnerId);
//            documentRequestDto.setKeyword(keyword);
//            documentRequestDto.setComment(comment);
//            documentRequestDto.setVersion(BigDecimal.valueOf(version)); // Initial version
//            documentRequestDto.setNotifyUsers(notifyUsers);
//            documentRequestDto.setDescription(description);
//            documentRequestDto.setDepartmentRoles(departmentRoles);
//            documentRequestDto.setNotifiedUserRoles(notifiedUserRoles);
//            documentRequestDto.setFolderId(folderId);
//
//            DocumentResponseDto savedDocument = documentFileService.saveDocument(documentRequestDto, file);
//            return new ResponseEntity<>(savedDocument, HttpStatus.CREATED);
//        } catch (DuplicateDocumentException e) {
//            return ResponseEntity.status(HttpStatus.CONFLICT)
//                    .body(new DocumentResponseDto(null, null, null, null, null, null, "CONFLICT", "Document with the same name already exists."));
//        } catch (FoldernotFoundException e) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                    .body(new DocumentResponseDto(null, null, null, null, null, null, "NOT_FOUND", "Folder with the specified ID does not exist."));
//        }
//        catch (DepartmentNotFoundException e) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                    .body(new DocumentResponseDto(null, null, null, null, null, null, "NOT_FOUND", e.getMessage()));
//        } catch (IllegalArgumentException e) {
//            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
//        } catch (Exception e) {
//            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
//        }
//    }
//


    private String getLoggedInUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName(); // Get the logged-in user name
    }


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

        // Retrieve document path using documentId
        Optional<DocumentEntity> documentOptional = documentRepository.findById(documentId);
        if (!documentOptional.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Document not found.");
        }

        DocumentEntity document = documentOptional.get();
        Path documentPath = Paths.get(document.getFilePath());

        // Check if the document file exists
        if (!Files.exists(documentPath)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Document file not found.");
        }

        // Determine the destination folder path using folderId
        Optional<Folder> folderOptional = folderRepository.findById(folderId);
        if (!folderOptional.isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Destination folder not found.");
        }

        Folder folder = folderOptional.get();
        Path destinationPath = Paths.get(folder.getLocalPath(), document.getFileName());

        try {
            // Move or copy the document to the destination folder
            Files.copy(documentPath, destinationPath);

            // Set headers for file download
            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + document.getFileName() + "\"");

            return ResponseEntity.ok("Document downloaded to folder successfully.");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error downloading document.");
        }
    }

    @GetMapping("/searchByFileName")
    public ResponseEntity<List<DocumentSearchDto>> searchFilesByName(@RequestParam String searchTerm) {
        List<DocumentSearchDto> results = documentDataWithPermissionService.searchFilesByName(searchTerm);
        return ResponseEntity.ok(results);
    }

    @PutMapping("/{documentId}/permissions")
    public ResponseEntity<String> editDocumentPermissions(
            @PathVariable Long documentId,
            @RequestBody DocumentEditPermissionDto request) {

        try {
            // Call the service to edit document permissions
            documentDataWithPermissionService.editDocumentPermissions(
                    documentId,
                    request.getDepartmentIds(),
                    request.getDepartmentRoles(),
                    request.getNotifyUserIds(),
                    request.getNotifyUserRoles()
            );
            return ResponseEntity.ok("Document permissions updated successfully.");
        } catch (IllegalArgumentException e) {
            // Handle invalid arguments
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            // Handle other errors
            return ResponseEntity.status(500).body("An error occurred while updating permissions.");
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
    public ResponseEntity<List<DocumentBulkUploadResponse>> uploadFilesWithPermissions(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam("folderId") Long folderId) {

        List<DocumentBulkUploadResponse> responses = documentDataWithPermissionService.saveFilesWithValidation(files, folderId);
        return ResponseEntity.ok(responses);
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
        List<DocumentSearchDto> documents = documentDataWithPermissionService.searchDocumentsByKeyword(keyword);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/searchByVersion")
    public ResponseEntity<List<DocumentSearchDto>> searchDocumentsByVersion(@RequestParam BigDecimal version) {
        List<DocumentSearchDto> documents = documentDataWithPermissionService.searchDocumentsByVersion(version);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/searchByDaterange")
    public ResponseEntity<List<DocumentSearchDto>> searchDocumentsByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        List<DocumentSearchDto> documents = documentDataWithPermissionService.searchDocumentsByDateRange(startDate, endDate);
        return ResponseEntity.ok(documents);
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
        List<PermissionResponseDto> permissions = documentDataWithPermissionService.getPermissionsByDocumentId(documentId);
        return ResponseEntity.ok(permissions);
    }

    @GetMapping("/{documentId}")
    public ResponseEntity<DocumentGetDto> getDocumentById(@PathVariable Long documentId) {
        DocumentGetDto document = fileService.getDocumentById(documentId);
        return ResponseEntity.ok(document);
    }

//    @GetMapping("/user/email/{email}")
//    public ResponseEntity<List<DocumentGetDto>> getDocumentsByUserEmail(@PathVariable String email) {
//        List<DocumentGetDto> documents = documentFileService.getDocumentsByUserEmail(email);
//        return ResponseEntity.ok(documents);
//    }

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
        long count = documentDataWithPermissionService.countDocumentsByDepartment(departmentId);
        return ResponseEntity.ok(count);
    }

//    @PostMapping("/convert/{documentId}")
//    public ResponseEntity<String> convertDocument(@PathVariable Long documentId, @RequestParam String targetExtension) {
//        try {
//            // Retrieve the original document
//            DocumentEntity originalDocument = documentRepository.findById(documentId)
//                    .orElseThrow(() -> new DocumentNotFoundException("Document not found"));
//
//            // Read the content of the original document
//            byte[] originalContent = documentFileService.readDocumentContent(originalDocument);
//
//            // Convert the document to the desired format
//            byte[] convertedContent = convertDocumentFormat(originalContent, targetExtension);
//
//            // Save the converted document
//            String newFileName = originalDocument.getFileName().replaceFirst("[.][^.]+$", "") + "." + targetExtension;
//            Path convertedFilePath = Paths.get(originalDocument.getFilePath()).getParent().resolve(newFileName);
//            Files.write(convertedFilePath, convertedContent);
//
//            return ResponseEntity.ok("Document converted successfully to " + targetExtension);
//        } catch (DocumentNotFoundException e) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Document not found.");
//        } catch (IOException e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error converting document.");
//        }
//    }
//
//    private byte[] convertDocumentFormat(byte[] originalContent, String targetExtension) {
//        // Implement the logic to convert the document format
//        // This might involve using a library like Apache POI, Aspose, or others
//        // Return the converted content as a byte array
//        return originalContent; // Placeholder for actual conversion logic
//    }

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
            byte[] encryptedBytes = AESFileEncryptionUtil.encryptFile(fileBytes, secretKey);

            // Overwrite the original file with encrypted content
            Files.write(filePath, encryptedBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

            // Store the encryption key as a Base64 string in the database
            String encodedKey = AESFileEncryptionUtil.encodeKey(secretKey);
            document.setEncryptionKey(encodedKey);
            documentRepository.save(document);

            return ResponseEntity.ok("Document encrypted successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error encrypting document.");
        }
    }

}


