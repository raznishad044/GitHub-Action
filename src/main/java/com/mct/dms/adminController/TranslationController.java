package com.mct.dms.adminController;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.AdminServices.LanguageTranslationService;

import net.sourceforge.tess4j.TesseractException;

// @CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/translate")
public class TranslationController {

    @Autowired
    private LanguageTranslationService languageTranslationService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file,
                                             @RequestParam("targetLang") String targetLang) {
        try {
            // Step 1: Extract text from image using OCR
            String extractedText = languageTranslationService.extractTextFromImage(file);

            // Step 2: Translate the extracted text using the Python script
            String translatedText = languageTranslationService.translateText(extractedText, targetLang);

            return ResponseEntity.ok(translatedText);
        } catch (TesseractException | IOException e) {
            return ResponseEntity.status(500).body("Error processing file: " + e.getMessage());
        }
    }
}
