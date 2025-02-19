package com.mct.dms.controller;
import java.io.IOException;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.exceptions.DepartmentNotFoundException;
import com.mct.dms.exceptions.DuplicateDocumentException;
import com.mct.dms.exceptions.FoldernotFoundException;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.responseDto.DocumentBulkUploadResponse;
import com.mct.dms.responseDto.DocumentResponseDto;
import com.mct.dms.dto.DocumentEditPermissionDto;
import com.mct.dms.dto.DocumentRequestDto;
import com.mct.dms.dto.DocumentSearchDto;
import com.mct.dms.services.DocumentDataWithPermissionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestBody;
@Slf4j
@RestController
@RequestMapping("/documents")
public class DocumentPermissionWithDataController {

    @Autowired
    private DocumentDataWithPermissionService documentFileService;

    @Value("${dms.base-folder-path}") // Base folder path from application.properties
    private String uploadDir;


    @Autowired
    private DocumentRepository documentRepository;

    @PostMapping("/save")
    public ResponseEntity<DocumentResponseDto> saveDocumentWithFileAndData(
            @RequestParam("assignToDepartmentIds") List<Long> assignToDepartmentIds,
            @RequestParam("assignToOwnerId") Long assignToOwnerId,
            @RequestParam("keyword") String keyword,
            @RequestParam("comment") String comment,
            @RequestParam("notifyUsers") List<Long> notifyUsers,
            @RequestParam("file") MultipartFile file,
            @RequestParam("description") String description,
            @RequestParam("departmentRoles") List<String> departmentRoles,
            @RequestParam("notifiedUserRoles") List<String> notifiedUserRoles,
            @RequestParam("folderId") Long folderId
    ) {

        log.debug("Received assignToDepartmentIds: {}", assignToDepartmentIds);
        log.debug("Received assignToOwnerId: {}", assignToOwnerId);
        log.debug("Received notifyUsers: {}", notifyUsers);
        try {
            // Automatically set the fields
            String createdBy = getLoggedInUsername(); // Get the current logged-in user
            LocalDate createdDate = LocalDate.now(); // Set current date
            Double version = 1.0; // Set initial version for new documents

            // Create the DTO and set values from user input
            DocumentRequestDto documentRequestDto = new DocumentRequestDto();
            documentRequestDto.setId(null); // Create a new document, so id is null
            documentRequestDto.setAssignToDepartmentIds(assignToDepartmentIds);
            documentRequestDto.setCreatedBy(createdBy);
            documentRequestDto.setCreatedDate(java.sql.Date.valueOf(createdDate)); // Convert LocalDate to Date
            documentRequestDto.setAssignToOwnerId(assignToOwnerId);
            documentRequestDto.setKeyword(keyword);
            documentRequestDto.setComment(comment);
            documentRequestDto.setVersion(version); // Initial version
            documentRequestDto.setNotifyUsers(notifyUsers);
            documentRequestDto.setDescription(description);
            documentRequestDto.setDepartmentRoles(departmentRoles);
            documentRequestDto.setNotifiedUserRoles(notifiedUserRoles);
            documentRequestDto.setFolderId(folderId);

            DocumentResponseDto savedDocument = documentFileService.saveDocument(documentRequestDto, file);
            return new ResponseEntity<>(savedDocument, HttpStatus.CREATED);
        } catch (DuplicateDocumentException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new DocumentResponseDto(null, null, null, null, null, 0, "CONFLICT", "Document with the same name already exists."));
        } catch (FoldernotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new DocumentResponseDto(null, null, null, null, null, 0, "NOT_FOUND", "Folder with the specified ID does not exist."));
        }
        catch (DepartmentNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new DocumentResponseDto(null, null, null, null, null, 0, "NOT_FOUND", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private String getLoggedInUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName(); // Get the logged-in user name
    }


    @GetMapping("/download/{documentId}")
    public ResponseEntity<String> downloadFile(@PathVariable Long documentId) {
        try {
            // Call the service method to download the file
            String newFilePath = documentFileService.downloadFile(documentId);
            return ResponseEntity.ok("File downloaded successfully to: " + newFilePath);
        } catch (IOException e) {
            // Log the error and return a 500 response
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An error occurred while downloading the file: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            // Handle specific exceptions and return a 400 response
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid request: " + e.getMessage());
        }
    }


    @GetMapping("/searchByFileName")
    public ResponseEntity<List<DocumentSearchDto>> searchFilesByName(@RequestParam String searchTerm) {
        List<DocumentSearchDto> results = documentFileService.searchFilesByName(searchTerm);
        return ResponseEntity.ok(results);
    }

    @PutMapping("/{documentId}/permissions")
    public ResponseEntity<String> editDocumentPermissions(
            @PathVariable Long documentId,
            @RequestBody DocumentEditPermissionDto request) {

        try {
            // Call the service to edit document permissions
            documentFileService.editDocumentPermissions(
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
            @RequestParam String fileName,
            @RequestParam String keyword,
            @RequestParam String comment,
            @RequestParam String description) {
        try {
            // Call the service to edit the document and get the response DTO
            DocumentResponseDto updatedDocument = documentFileService.editDocument(id, fileName, keyword, comment, description);
            return ResponseEntity.ok(updatedDocument);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @PostMapping("/upload")
    public ResponseEntity<List<DocumentBulkUploadResponse>> uploadDocuments(@RequestParam("files") List<MultipartFile> files,@RequestParam Long folderId) {
        List<DocumentBulkUploadResponse> responseDtos = documentFileService.saveFilesWithValidation(files,folderId);
        return ResponseEntity.ok(responseDtos);
    }

    @GetMapping("/by-folder/{folderId}")
    public ResponseEntity<List<DocumentResponseDto>> getDocumentsByFolderId(@PathVariable Long folderId) {
        log.debug("Received request to get documents by folderId: {}", folderId);
        try {
            List<DocumentResponseDto> documents = documentFileService.getDocumentsByFolderId(folderId);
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
        List<DocumentSearchDto> documents = documentFileService.searchDocumentsByKeyword(keyword);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/searchByVersion")
    public ResponseEntity<List<DocumentSearchDto>> searchDocumentsByVersion(@RequestParam double version) {
        List<DocumentSearchDto> documents = documentFileService.searchDocumentsByVersion(version);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/searchByDaterange")
    public ResponseEntity<List<DocumentSearchDto>> searchDocumentsByDateRange(
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") Date endDate) {
        List<DocumentSearchDto> documents = documentFileService.searchDocumentsByDateRange(startDate, endDate);
        return ResponseEntity.ok(documents);
    }
}





