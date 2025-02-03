package com.mct.dms.controller;

import java.io.File;
import java.nio.file.Paths;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.repositories.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.services.WatermarkService;

@RestController
@RequestMapping("/watermark")
public class WatermarkController {

    @Value("${dms.base-folder-path}")
    private String baseFolderPath;

    @Autowired
    private WatermarkService pdfWatermarkUtil;

    @Autowired
    private DocumentRepository documentRepository;

    @PostMapping("/add")
    public ResponseEntity<String> addWatermark(@RequestParam("documentId") Long documentId,
                                               @RequestParam("watermarkText") String watermarkText) {
        DocumentEntity document = documentRepository.findById(documentId).orElse(null);
        if (document == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Document not found");
        }

        String originalFilePath = document.getFilePath();
        String watermarkedFilePath = Paths.get(baseFolderPath, "watermarked_" + document.getFileName()).toString();

        try {
            // Save the uploaded file to the specified location
          //  file.transferTo(new File(originalFilePath));

            // Add watermark to the PDF
            pdfWatermarkUtil.addWatermark(originalFilePath, watermarkedFilePath, watermarkText);

            return ResponseEntity.ok("Watermarked PDF created successfully: " + watermarkedFilePath);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error processing the PDF: " + e.getMessage());
        }
    }

}
