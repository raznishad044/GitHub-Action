//package com.mct.dms.adminController;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.mct.dms.AdminServices.LanguageTranslationService;
//
//// @CrossOrigin(origins = "*", maxAge = 3600)
//@RestController
//@RequestMapping("/translate")
//public class TranslationController {
//
//    @Autowired
//    private LanguageTranslationService languageTranslationService;
//
//    @PostMapping("/upload")
//    public ResponseEntity<String> uploadFile(@RequestParam("documentId") Long documentId,
//            @RequestParam("targetLang") String targetLang) {
//        try {
//            // Step 1: Extract text from the document stored in the database using OCR
//            String extractedText = languageTranslationService.extractTextFromDocument(documentId);
//
//            // Step 2: Translate the extracted text using the Python script
//            String translatedText = languageTranslationService.translateText(extractedText, targetLang);
//
//            // Return the translated text
//            return ResponseEntity.ok(translatedText);
//        } catch (Exception e) {
//            // Handle errors (e.g., document not found, OCR/Translation issues)
//            return ResponseEntity.status(500).body("Error processing document: " + e.getMessage());
//        }
//    }
//
//}
