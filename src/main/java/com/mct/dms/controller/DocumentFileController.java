package com.mct.dms.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.mct.dms.dto.ApiResponse;
import com.mct.dms.entities.Folder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.dto.DocumentGetDto;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.services.DocumentFileService;

@RestController
@RequestMapping("/document")
public class DocumentFileController {

    @Autowired
    private DocumentFileService documentFileService;

//    @PostMapping("/upload")
//    public ResponseEntity<List<DocumentEntity>> uploadFiles(@RequestParam("files") List<MultipartFile> files) {
//        List<DocumentEntity> savedDocuments = documentFileService.saveFilesWithValidation(files);
//        return ResponseEntity.ok(savedDocuments);
//    }

    @PostMapping("/upload")
    public ResponseEntity<List<DocumentGetDto>> uploadFiles(@RequestParam("files") List<MultipartFile> files, Folder folderId) {
        List<DocumentEntity> savedDocuments = documentFileService.saveFilesWithValidation(files,folderId);

        List<DocumentGetDto> documentDtos = savedDocuments.stream()
                .map(doc -> {
                    // Ensure assignToDepartments is not null before calling stream()
                    if (doc.getAssignToDepartments() == null) {
                        doc.setAssignToDepartments(new ArrayList<>()); // Initialize if null
                    }
                    return documentFileService.convertToDocumentGetDto(doc);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(documentDtos);
    }


    @GetMapping("/getAll")
    public ResponseEntity<List<DocumentGetDto>> getAllDocuments() {
        List<DocumentGetDto> documents = documentFileService.getAllDocuments();
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/{keyword}")
    public List<DocumentEntity> findByKeyword(@PathVariable String keyword) {
        return documentFileService.findByKeyword(keyword);
    }

//    @DeleteMapping("/delete/{id}")
//    public void deleteById(@PathVariable Long id) {
//
//        documentFileService.deleteById(id);
//    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse> deleteById(@PathVariable Long id) {
        try {
            documentFileService.deleteById(id);
            return ResponseEntity.ok(new ApiResponse(true, "Document deleted successfully."));
        } catch (IllegalArgumentException e) {
            // Handle case where document is not found
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse(false, e.getMessage()));
        } catch (IllegalStateException e) {
            // Handle case where document cannot be deleted due to mappings
            return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiResponse(false, e.getMessage()));
        } catch (Exception e) {
            // Handle any other unexpected exceptions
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
            return ResponseEntity.status(500).body(null);
        }
    }

    @PostMapping("/{documentId}/archive")
    public ResponseEntity<Void> archiveDocument(@PathVariable Long documentId) {
        documentFileService.archiveDocumentAndPermissions(documentId);
        return ResponseEntity.noContent().build();
    }


    @DeleteMapping("/deleteArchived/{documentId}")
    public ResponseEntity<Void> deleteArchivedDocumentById(@PathVariable Long documentId) {
        documentFileService.deleteArchivedDocumentById(documentId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/restore/{documentId}")
    public ResponseEntity<Void> restoreArchivedDocumentById(@PathVariable Long documentId) {
        documentFileService.restoreArchivedDocumentById(documentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/archivedDocuments")
    public ResponseEntity<List<DocumentGetDto>> getArchivedDocuments() {
        List<DocumentGetDto> archivedDocs = documentFileService.getArchivedDocuments();
        return ResponseEntity.ok(archivedDocs);
    }

    @GetMapping("/user/archived")
    public ResponseEntity<List<DocumentGetDto>> getArchivedDocumentsByCreatedBy(@RequestParam String createdBy) {
        List<DocumentGetDto> archivedDocuments = documentFileService.getArchivedDocumentsByCreatedBy(createdBy);
        return ResponseEntity.ok(archivedDocuments);
    }



}
