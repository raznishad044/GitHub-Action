package com.mct.dms.controller;

import java.io.File;
import java.nio.file.Paths;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.services.AuditLogService;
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
    private WatermarkService pdfWatermarkUtil;

    @Autowired
    private DocumentRepository documentRepository;


    @Autowired
    private AuditLogService auditLogService;



    @PostMapping("/add")
    public ResponseEntity<String> addWatermark(@RequestParam("documentId") Long documentId,
                                               @RequestParam("watermarkText") String watermarkText) {
        DocumentEntity document = documentRepository.findById(documentId).orElse(null);
        if (document == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Document not found");
        }

        String originalFilePath = document.getFilePath();
        String originalFolderPath = Paths.get(originalFilePath).getParent().toString();
        String watermarkedFilePath = Paths.get(originalFolderPath, "watermarked_" + document.getFileName()).toString();

        try {
            // Add watermark to the PDF
            pdfWatermarkUtil.addWatermark(originalFilePath, watermarkedFilePath, watermarkText);
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String loggedInUserEmail = authentication.getName();

            // Log the action
            auditLogService.logAction("ADD_WATERMARK", "Document", documentId, loggedInUserEmail);

            return ResponseEntity.ok("Watermarked PDF created successfully: " + watermarkedFilePath);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing the PDF: " + e.getMessage());
}
    }

}
