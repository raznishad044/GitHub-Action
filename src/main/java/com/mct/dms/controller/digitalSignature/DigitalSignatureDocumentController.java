package com.mct.dms.controller.digitalSignature;

import com.mct.dms.dto.digitalSignature.DigitalSignatureDTO;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.services.digitalSignture.DigitalSignatureDocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;


@RestController
@RequestMapping("/digital-Signature")
public class DigitalSignatureDocumentController {

    private final DocumentRepository documentRepository;
    private final DigitalSignatureDocumentService digitalSignatureDocumentService;

    public DigitalSignatureDocumentController(
            DocumentRepository documentRepository,
            DigitalSignatureDocumentService digitalSignatureDocumentService) {
        this.documentRepository = documentRepository;
        this.digitalSignatureDocumentService = digitalSignatureDocumentService;
    }

    /**
     * Sign a document using its documentId.
     * @param userId The ID of the user signing the document.
     * @param documentId The ID of the document to be signed.
     * @return ResponseEntity with signed file details.
     */
    @PostMapping("/{documentId}/sign")
    public ResponseEntity<?> signDocument(@RequestParam Long userId, @PathVariable Long documentId) {
        try {
            // ✅ Get document path from DB using documentId
            String filePath = documentRepository.findPathById(documentId);
            if (filePath == null || filePath.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Document not found for ID: " + documentId);
            }

            File documentFile = new File(filePath);
            File signedFile = digitalSignatureDocumentService.signDocument(userId, documentId);

            return ResponseEntity.ok("Document signed successfully! Signed File: " + signedFile.getAbsolutePath());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error signing document: " + e.getMessage());
        }
    }

    /**
     * Verify the digital signature of a document.
     * @param userId The ID of the user verifying the document.
     * @param documentId The ID of the document to be verified.
     * @return ResponseEntity indicating if the signature is valid.
     */
    @GetMapping("/{documentId}/verify")
    public ResponseEntity<?> verifySignature(@RequestParam Long userId, @PathVariable Long documentId) {
        try {
            // ✅ Get document path from DB
            String filePath = documentRepository.findPathById(documentId);
            if (filePath == null || filePath.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Document not found for ID: " + documentId);
            }

            File documentFile = new File(filePath);
            boolean isValid = digitalSignatureDocumentService.verifySignature(userId, documentId);

            if (isValid) {
                return ResponseEntity.ok("Digital signature is VALID for document ID: " + documentId);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Digital signature is INVALID for document ID: " + documentId);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error verifying signature: " + e.getMessage());
        }
    }
}
