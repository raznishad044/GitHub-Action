package com.mct.dms.controller;

import com.mct.dms.dto.ApiResponse;
import com.mct.dms.dto.DocumentGetDto;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.Folder;
import com.mct.dms.services.DocumentFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/document")
public class DocumentFileController {

    @Autowired
    private DocumentFileService documentFileService;

    @PostMapping("/upload")
    public ResponseEntity<List<DocumentGetDto>> uploadFiles(@RequestParam("files") List<MultipartFile> files, Folder folderId) {
        try {
            List<DocumentEntity> savedDocuments = documentFileService.saveFilesWithValidation(files, folderId);

            List<DocumentGetDto> documentDtos = savedDocuments.stream()
                    .map(doc -> {
                        if (doc.getAssignToDepartments() == null) {
                            doc.setAssignToDepartments(new ArrayList<>());
                        }
                        return documentFileService.convertToDocumentGetDto(doc);
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(documentDtos);
        } catch (Exception e) {
            log.error("Error uploading files: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<DocumentGetDto>> getAllDocuments() {
        try {
            List<DocumentGetDto> documents = documentFileService.getAllDocuments();
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("Error fetching all documents: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/{keyword}")
    public ResponseEntity<List<DocumentEntity>> findByKeyword(@PathVariable String keyword) {
        try {
            List<DocumentEntity> documents = documentFileService.findByKeyword(keyword);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("Error finding documents by keyword: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse> deleteById(@PathVariable Long id) {
        try {
            documentFileService.deleteById(id);
            return ResponseEntity.ok(new ApiResponse(true, "Document deleted successfully."));
        } catch (IllegalArgumentException e) {
            log.warn("Document not found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException e) {
            log.warn("Document cannot be deleted due to mappings: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error deleting document: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(false, "An unexpected error occurred: " + e.getMessage()));
        }
    }


    @PostMapping("/move")
    public ResponseEntity<DocumentEntity> moveDocumentToFolder(
            @RequestParam Long documentId,
            @RequestParam Long folderId) {

        try {
            DocumentEntity updatedDocument = documentFileService.moveDocumentToFolder(documentId, folderId);
            return ResponseEntity.ok(updatedDocument);
        } catch (Exception e) {
            log.error("Error moving document to folder: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(null);
        }
    }

    @PostMapping("/{documentId}/archive")
    public ResponseEntity<ApiResponse> archiveDocument(@PathVariable Long documentId) {
        try {
            documentFileService.archiveDocumentAndPermissions(documentId);
            return ResponseEntity.ok(new ApiResponse(true, "Document archived successfully."));
        } catch (Exception e) {
            log.error("Error archiving document: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(false, "An unexpected error occurred: " + e.getMessage()));
        }
    }


    @DeleteMapping("/deleteArchived/{documentId}")
    public ResponseEntity<ApiResponse> deleteArchivedDocumentById(@PathVariable Long documentId) {
        try {
            documentFileService.deleteArchivedDocumentById(documentId);
            return ResponseEntity.ok(new ApiResponse(true, "Archived document deleted successfully."));
        } catch (Exception e) {
            log.error("Error deleting archived document: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(false, "An unexpected error occurred: " + e.getMessage()));
        }
    }

    @PostMapping("/restore/{documentId}")
    public ResponseEntity<ApiResponse> restoreArchivedDocumentById(@PathVariable Long documentId) {
        try {
            documentFileService.restoreArchivedDocumentById(documentId);
            return ResponseEntity.ok(new ApiResponse(true, "Archived document restored successfully."));
        } catch (Exception e) {
            log.error("Error restoring archived document: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse(false, "An unexpected error occurred: " + e.getMessage()));
        }
    }

    @GetMapping("/archivedDocuments")
    public ResponseEntity<List<DocumentGetDto>> getArchivedDocuments() {
        try {
            List<DocumentGetDto> archivedDocs = documentFileService.getArchivedDocuments();
            return ResponseEntity.ok(archivedDocs);
        } catch (Exception e) {
            log.error("Error fetching archived documents: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/user/archived")
    public ResponseEntity<List<DocumentGetDto>> getArchivedDocumentsByCreatedBy(@RequestParam String createdBy) {
        try {
            List<DocumentGetDto> archivedDocuments = documentFileService.getArchivedDocumentsByCreatedBy(createdBy);
            return ResponseEntity.ok(archivedDocuments);
        } catch (Exception e) {
            log.error("Error fetching archived documents by creator: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}
