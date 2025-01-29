package com.mct.dms.controller;

import com.mct.dms.dto.DocumentEditPermissionDto;
import com.mct.dms.dto.DocumentRequestDto;
import com.mct.dms.dto.DocumentSearchDto;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.exceptions.DocumentNotFoundException;
import com.mct.dms.exceptions.FileStorageException;
import com.mct.dms.exceptions.InvalidPermissionException;
import com.mct.dms.services.DocumentDataWithPermissionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/documents")
public class DocumentPermissionWithDataController {

    @Autowired
    private DocumentDataWithPermissionService documentFileService;

    @PostMapping("/save")
    public ResponseEntity<?> saveDocumentWithFileAndData(
            @RequestParam("assignToDepartmentIds") List<Long> assignToDepartmentIds,
            @RequestParam("assignToOwnerId") Long assignToOwnerId,
            @RequestParam("keyword") String keyword,
            @RequestParam("comment") String comment,
            @RequestParam("notifyUsers") List<Long> notifyUsers,
            @RequestPart("file") MultipartFile file,
            @RequestParam("description") String description,
            @RequestParam("departmentRoles") List<String> departmentRoles,
            @RequestParam("notifiedUserRoles") List<String> notifiedUserRoles
    ) {
        log.debug("Starting document save process with file: {}", file.getOriginalFilename());

        try {
            DocumentRequestDto documentRequestDto = createDocumentRequestDto(
                    assignToDepartmentIds, assignToOwnerId, keyword, comment,
                    notifyUsers, description, departmentRoles, notifiedUserRoles
            );

            DocumentEntity savedDocument = documentFileService.saveOrUpdateDocument(documentRequestDto, file);
            log.info("Successfully saved document: {}", savedDocument.getFileName());
            return new ResponseEntity<>(savedDocument, HttpStatus.CREATED);

        } catch (IllegalArgumentException e) {
            log.error("Invalid input parameters: {}", e.getMessage());
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse("Invalid input parameters", e.getMessage()));

        } catch (FileStorageException e) {
            log.error("File storage error: {}", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("File storage error", e.getMessage()));

        } catch (Exception e) {
            log.error("Unexpected error while saving document", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Internal server error", "An unexpected error occurred"));
        }
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<?> downloadFile(@PathVariable("id") Long documentId) {
        try {
            File file = documentFileService.downloadFile(documentId);
            FileSystemResource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getName() + "\"")
                    .body(resource);

        } catch (DocumentNotFoundException e) {
            log.error("Document not found: {}", documentId);
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Document not found", e.getMessage()));

        } catch (IOException e) {
            log.error("Error while downloading file: {}", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Download error", "Could not download the requested file"));
        }
    }

    @GetMapping("/searchFiles")
    public ResponseEntity<?> searchFilesByName(@RequestParam String searchTerm) {
        try {
            List<DocumentSearchDto> results = documentFileService.searchFilesByName(searchTerm);
            return ResponseEntity.ok(results);

        } catch (Exception e) {
            log.error("Error while searching files: {}", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Search error", "Could not complete the search operation"));
        }
    }

    @PutMapping("/{documentId}/permissions")
    public ResponseEntity<?> editDocumentPermissions(
            @PathVariable Long documentId,
            @RequestBody DocumentEditPermissionDto request) {
        try {
            documentFileService.editDocumentPermissions(
                    documentId,
                    request.getDepartmentIds(),
                    request.getDepartmentRoles(),
                    request.getNotifyUserIds(),
                    request.getNotifyUserRoles()
            );
            return ResponseEntity.ok("Document permissions updated successfully");

        } catch (DocumentNotFoundException e) {
            log.error("Document not found for permission update: {}", documentId);
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Document not found", e.getMessage()));

        } catch (InvalidPermissionException e) {
            log.error("Invalid permission request: {}", e.getMessage());
            return ResponseEntity
                    .badRequest()
                    .body(new ErrorResponse("Invalid permission", e.getMessage()));

        } catch (Exception e) {
            log.error("Error while updating permissions: {}", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Permission update error", "Could not update document permissions"));
        }
    }

    @PutMapping("/edit/{id}")
    public ResponseEntity<?> editDocument(
            @PathVariable Long id,
            @RequestParam String fileName,
            @RequestParam String keyword,
            @RequestParam String comment,
            @RequestParam String description) {
        try {
            DocumentEntity updatedDocument = documentFileService.editDocument(
                    id, fileName, keyword, comment, description
            );
            return ResponseEntity.ok(updatedDocument);

        } catch (DocumentNotFoundException e) {
            log.error("Document not found for editing: {}", id);
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse("Document not found", e.getMessage()));

        } catch (Exception e) {
            log.error("Error while editing document: {}", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Edit error", "Could not edit the document"));
        }
    }

    private DocumentRequestDto createDocumentRequestDto(
            List<Long> assignToDepartmentIds, Long assignToOwnerId,
            String keyword, String comment, List<Long> notifyUsers,
            String description, List<String> departmentRoles,
            List<String> notifiedUserRoles) {

        DocumentRequestDto dto = new DocumentRequestDto();
        dto.setId(null);
        dto.setAssignToDepartmentIds(assignToDepartmentIds);
        dto.setCreatedBy(getLoggedInUsername());
        dto.setCreatedDate(java.sql.Date.valueOf(LocalDate.now()));
        dto.setAssignToOwnerId(assignToOwnerId);
        dto.setKeyword(keyword);
        dto.setComment(comment);
        dto.setVersion(1.0);
        dto.setNotifyUsers(notifyUsers);
        dto.setDescription(description);
        dto.setDepartmentRoles(departmentRoles);
        dto.setNotifiedUserRoles(notifiedUserRoles);

        return dto;
    }

    private String getLoggedInUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }

    @lombok.Data
    private static class ErrorResponse {
        private final String error;
        private final String message;
    }
}
