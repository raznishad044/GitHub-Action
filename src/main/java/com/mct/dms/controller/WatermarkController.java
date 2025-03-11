package com.mct.dms.controller;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.services.AuditLogService;
import com.mct.dms.services.DocumentDataWithPermissionService;
import jakarta.transaction.Transactional;
import org.apache.tomcat.util.http.fileupload.disk.DiskFileItemFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.services.WatermarkService;

@RestController
@RequestMapping("/watermark")
public class WatermarkController {

    @Autowired
    private WatermarkService watermarkService;

    @Autowired
    private DocumentRepository documentRepository;


    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private DocumentDataWithPermissionService documentService;



//    @PostMapping("/add")
//    public ResponseEntity<String> addWatermark(@RequestParam("documentId") Long documentId,
//                                               @RequestParam("watermarkText") String watermarkText) {
//        DocumentEntity document = documentRepository.findById(documentId).orElse(null);
//        if (document == null) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Document not found");
//        }
//
//        String originalFilePath = document.getFilePath();
//        String originalFolderPath = Paths.get(originalFilePath).getParent().toString();
//        String watermarkedFilePath = Paths.get(originalFolderPath, "watermarked_" + document.getFileName()).toString();
//
//        try {
//            // Add watermark to the PDF
//            watermarkService.addWatermark(originalFilePath, watermarkedFilePath, watermarkText);
//            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//            String loggedInUserEmail = authentication.getName();
//
//            // Log the action
//            auditLogService.logAction("ADD_WATERMARK", "Document", documentId, loggedInUserEmail);
//
//            return ResponseEntity.ok("Watermarked PDF created successfully: " + watermarkedFilePath);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Error processing the PDF: " + e.getMessage());
//}
//    }

    @Transactional
    @PostMapping("/add")
    public ResponseEntity<String> addWatermark(@RequestParam("documentId") Long documentId,
                                               @RequestParam("watermarkText") String watermarkText,
                                               @RequestParam("folderId") Long folderId) {
        DocumentEntity document = documentRepository.findById(documentId).orElse(null);
        if (document == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Document not found");
        }

        String originalFilePath = document.getFilePath();
        String originalFolderPath = Paths.get(originalFilePath).getParent().toString();
        String watermarkedFileName = "watermarked_" + document.getFileName();
        String watermarkedFilePath = Paths.get(originalFolderPath, watermarkedFileName).toString();

        try {
            // Add watermark to the PDF
            watermarkService.addWatermark(originalFilePath, watermarkedFilePath, watermarkText);

            // Read the watermarked file into a byte array
            Path path = Paths.get(watermarkedFilePath);
            byte[] content = Files.readAllBytes(path);

            // Create MultipartFile without using MockMultipartFile
            MultipartFile watermarkedFile = new MultipartFile() {
                @Override
                public String getName() { return "file"; }

                @Override
                public String getOriginalFilename() { return watermarkedFileName; }

                @Override
                public String getContentType() { return "application/pdf"; }

                @Override
                public boolean isEmpty() { return content.length == 0; }

                @Override
                public long getSize() { return content.length; }

                @Override
                public byte[] getBytes() { return content; }

                @Override
                public InputStream getInputStream() { return new ByteArrayInputStream(content); }

                @Override
                public void transferTo(File dest) throws IOException {
                    Files.write(dest.toPath(), content);
                }
            };

            // Save the watermarked document using the saveFile method
            documentService.saveFile(watermarkedFile, folderId);

            // Get the logged-in user's email
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String loggedInUserEmail = authentication.getName();

            // Log the action
            auditLogService.logAction("ADD_WATERMARK", "Document", documentId, loggedInUserEmail);

            return ResponseEntity.ok("Watermarked PDF created and saved successfully: " + watermarkedFilePath);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing the PDF: " + e.getMessage());
        }
    }
    
}
