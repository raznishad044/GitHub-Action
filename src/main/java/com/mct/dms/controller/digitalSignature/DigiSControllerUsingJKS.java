package com.mct.dms.controller.digitalSignature;

import com.mct.dms.dto.digitalSignature.DigitalSignatureDTO;
import com.mct.dms.services.digitalSignture.DigitalDocsSignature;
import com.mct.dms.services.digitalSignture.DigitalSignatureUsingJKS;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/digitalSignature")
public class DigiSControllerUsingJKS {

    private final DigitalDocsSignature digitalDocsSignature;

    private final DigitalSignatureUsingJKS digitalSignatureUsingJKS;

    public DigiSControllerUsingJKS(DigitalDocsSignature digitalDocsSignature, DigitalSignatureUsingJKS digitalSignatureUsingJKS) {
        this.digitalDocsSignature = digitalDocsSignature;
        this.digitalSignatureUsingJKS = digitalSignatureUsingJKS;
    }

    @PostMapping("/signDocument")
    public ResponseEntity<Map<String, Object>> signDocument(@RequestBody DigitalSignatureDTO digitalSignatureDTO) {
        try {
            Long documentId = digitalSignatureDTO.getDocumentId();
            String signerName = digitalSignatureDTO.getSignerName();
            Long folderId = digitalSignatureDTO.getFolderId();

            if (documentId == null || signerName == null || signerName.isEmpty() || folderId == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "documentId, signerName, and folderId are required!"));
            }

            // Sign the document & get result
            Map<String, String> result = digitalSignatureUsingJKS.signDocument(documentId, signerName, folderId);

            // Construct response
            Map<String, Object> response = new HashMap<>();
            response.put("message", "✅ Document signed successfully!");
            response.put("signedPdfFilePath", result.get("signedPdfFilePath"));
            response.put("originalDocxFilePath", result.get("originalDocxFilePath"));
            response.put("signerName", signerName);
            response.put("signingTime", new Date());
            response.put("documentHash", result.get("hash"));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "⚠️ Error signing document: " + e.getClass().getName() + " - " + e.getMessage()));
        }
    }

    @PostMapping("/verify/{documentId}")
    public ResponseEntity<Map<String, Object>> verifySignature(@PathVariable Long documentId) {
        try {
            boolean isValid = digitalSignatureUsingJKS.verifySignature(documentId);

            Map<String, Object> response = new HashMap<>();
            response.put("message", isValid ? "✅ Signature is VALID" : "❌ Signature is INVALID");
            response.put("documentId", documentId);
            response.put("verificationTime", new Date());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "⚠️ Verification failed: " + e.getMessage()));
        }
    }

//    @PostMapping("/signDocument")
//    public ResponseEntity<Map<String, Object>> signDocument(@RequestBody DigitalSignatureDTO digitalSignatureDTO) {
//        try {
//            Long documentId = digitalSignatureDTO.getDocumentId();
//            String signerName = digitalSignatureDTO.getSignerName();
//            Long folderId = digitalSignatureDTO.getFolderId();
//
//            if (documentId == null || signerName == null || signerName.isEmpty() || folderId == null) {
//                return ResponseEntity.badRequest().body(Map.of("error", "documentId, signerName, and folderId are required!"));
//            }
//
//            // Sign the document & get result
//            Map<String, String> result = digitalSignatureUsingJKS.signDocument(documentId, signerName, folderId);
//
//            // Construct response
//            Map<String, Object> response = new HashMap<>();
//            response.put("message", "✅ Document signed successfully!");
//            response.put("signedFilePath", result.get("filePath"));
//            response.put("signerName", signerName);
//            response.put("signingTime", new Date());
//            response.put("documentHash", result.get("hash"));
//
//            return ResponseEntity.ok(response);
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(Map.of("error", "⚠️ Error signing document: " + e.getClass().getName() + " - " + e.getMessage()));
//        }
//    }
//
//
//    @PostMapping("/verify/{documentId}")
//    public ResponseEntity<Map<String, Object>> verifySignature(@PathVariable Long documentId) {
//        try {
//            boolean isValid = digitalSignatureUsingJKS.verifySignature(documentId);
//
//            Map<String, Object> response = new HashMap<>();
//            response.put("message", isValid ? "✅ Signature is VALID" : "❌ Signature is INVALID");
//            response.put("documentId", documentId);
//            response.put("verificationTime", new Date());
//
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(Map.of("error", "⚠️ Verification failed: " + e.getMessage()));
//        }
//    }

}





