package com.mct.dms.controller;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.services.DocumentService;

// @CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/uploadFiles")
public class DocumentController {

    private static final Logger log = LoggerFactory.getLogger(DocumentController.class);

    @Autowired
    private DocumentService documentService;

    // @Autowired
    // private DocumentRepository fileRepository;

    // Endpoint to upload a new file or update an existing file
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file,
                                             //@RequestParam("createdBy") String createdBy,
                                             @RequestParam("assignToOwner") String assignToOwner,
                                             @RequestParam("notifyUser") String notifyUser,
                                             @RequestParam("assignToDepartment") String assignToDepartment,
                                             @RequestParam("keyword") String keyword,
                                             @RequestParam("comment") String comment,
                                             @RequestParam("description") String description) {
        // Call the service to save the file
        String response = documentService.saveFile(file,  assignToOwner, notifyUser, assignToDepartment, keyword, comment, description, 1L);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public Optional<DocumentEntity> getById(@PathVariable Long id) {
        return documentService.getById(id);
    }

    @GetMapping("/getAll")
    public List<DocumentEntity> getAll() {
        return documentService.getAll();
    }

    @GetMapping("/{keyword}")
    public List<DocumentEntity> findByKeyword(@PathVariable String keyword) {
        return documentService.findByKeyword(keyword);
    }

    @GetMapping("/{assignToDepartment}")
    public List<DocumentEntity> findByDepartment(@PathVariable String assignToDepartment) {

        return documentService.findByDepartment(assignToDepartment);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteById(@PathVariable Long id)
    {
        documentService.deleteById(id);
    }

    @GetMapping("/search")
    public List<DocumentEntity> searchFiles(@RequestParam String searchTerm) {
        return documentService.searchFiles(searchTerm);
    }

    @GetMapping("/{id}/filename")
    public ResponseEntity<String> getFileNameById(@PathVariable Long id) {
        String fileName = documentService.getFileNameById(id);

        if (fileName != null) {
            return ResponseEntity.ok(fileName);
        } else {
            return ResponseEntity.notFound().build();
        }
    }



}
