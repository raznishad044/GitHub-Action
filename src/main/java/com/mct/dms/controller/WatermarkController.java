package com.mct.dms.controller;

import java.io.File;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private WatermarkService pdfWatermarkUtil;
    @PostMapping("/add")
    public ResponseEntity<String> addWatermark(@RequestParam("file") MultipartFile file,
                                               @RequestParam("watermarkText") String watermarkText) {
        // Use an absolute path or dynamically create a path relative to the current working directory
        String uploadDir = Paths.get(System.getProperty("user.dir"), "uploads").toString(); // Using the current working directory

        // Ensure the upload directory exists
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs(); // Create directory if it does not exist
        }

        // Use the absolute path to save the uploaded file and the watermarked file
        String originalFilePath = Paths.get(uploadDir, file.getOriginalFilename()).toString();
        String watermarkedFilePath = Paths.get(uploadDir, "watermarked_" + file.getOriginalFilename()).toString();

        try {
            // Save the uploaded file to the specified location
            file.transferTo(new File(originalFilePath));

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
