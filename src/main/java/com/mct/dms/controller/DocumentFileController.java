package com.mct.dms.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    @GetMapping("/{id}")
    public Optional<DocumentEntity> getById(@PathVariable Long id) {
        return documentFileService.getById(id);
    }

    // @GetMapping("/getAll")
    // public List<DocumentEntity> getAll() {
    //     return documentFileService.getAll();
    // }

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
    public void deleteById(@PathVariable Long id)
    {
        documentFileService.deleteById(id);
    }


    /**
     * Endpoint to update document details and assign a department to the document.
     *
     * @param id             the ID of the document to update
     * @param departmentId   the ID of the department to assign the document to
     * @param documentEntity the updated document details
     * @return ResponseEntity containing the updated document
     */


    @PutMapping("/{id}/update")
    public ResponseEntity<DocumentEntity> updateDocument(
            @PathVariable Long id,
            @RequestParam List<Long> departmentIds,
            @RequestParam Long assignToOwnerId,
            @RequestBody DocumentEntity documentEntity) {
        try {
            DocumentEntity updatedDocument = documentFileService.updateDocumentDetails(id, departmentIds, assignToOwnerId, documentEntity);
            return new ResponseEntity<>(updatedDocument, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }
}