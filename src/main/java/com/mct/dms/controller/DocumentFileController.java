package com.mct.dms.controller;

import java.util.List;

import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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

    /**
     * Endpoint to upload multiple files with validation.
     *
     * @param files list of files to upload
     * @return ResponseEntity containing the list of saved documents
     */
    @PostMapping("/upload")
    public ResponseEntity<List<DocumentEntity>> uploadFiles(@RequestParam("files") List<MultipartFile> files) {
        List<DocumentEntity> savedDocuments = documentFileService.saveFilesWithValidation(files);
        return ResponseEntity.ok(savedDocuments);
    }

    //  @GetMapping("/search")
    // public List<DocumentEntity> searchFiles(@RequestParam String searchTerm) {
    //     return documentFileService.searchFiles(searchTerm);
    // }
    // @GetMapping("/{id}")
    // public Optional<DocumentEntity> getById(@PathVariable Long id) {
    //     return documentFileService.getById(id);
    // }
//    @GetMapping("/get")
//    public List<DocumentEntity> getAll() {
//        return documentFileService.getAll();
//    }

    @GetMapping("/getAll")
    public ResponseEntity<List<DocumentGetDto>> getAllDocuments() {
        List<DocumentGetDto> documents = documentFileService.getAllDocuments();
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/{keyword}")
    public List<DocumentEntity> findByKeyword(@PathVariable String keyword) {
        return documentFileService.findByKeyword(keyword);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteById(@PathVariable Long id) {

        documentFileService.deleteById(id);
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

//    @DeleteMapping("/deleteAllArchived")
//    public ResponseEntity<Void> deleteArchivedDocuments() {
//        documentFileService.deleteArchivedDocuments();
//        return ResponseEntity.noContent().build();
//    }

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

    @GetMapping("/generate-link/{id}")
    public ResponseEntity<String> generateDocumentLink(@PathVariable Long id) {
        try {
            String fileUrl = documentFileService.generateDocumentLink(id);
            return ResponseEntity.ok("Document Link: " + fileUrl);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/view/{id}")
    public ResponseEntity<Resource> viewDocument(@PathVariable Long id) {
        try {
            Resource resource = (Resource) documentFileService.getDocumentById(id);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getClass() + "\"")
                    .body(resource);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }



}
