package com.mct.dms.controller.digitalSignature;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.dto.digitalSignature.DigitalSignatureDTO;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.responseDto.DocumentResponseDto;
import com.mct.dms.services.DocumentDataWithPermissionService;
import com.mct.dms.services.digitalSignture.ByteArrayMultipartFile;
import com.mct.dms.services.digitalSignture.DigitalDocsSignature;
import com.mct.dms.services.digitalSignture.DigitalSignatureService;


@RestController
@RequestMapping("/digital-signature")
public class DigitalSignatureController {

    private final DocumentRepository documentRepository;
    private final DigitalDocsSignature digitalDocsSignature;
    private final DigitalSignatureService digitalSignatureService;

    private final DocumentDataWithPermissionService documentDataWithPermissionService;

    public DigitalSignatureController(
            DocumentRepository documentRepository,
            DigitalDocsSignature digitalDocsSignature,
            DigitalSignatureService digitalSignatureService, DocumentDataWithPermissionService documentDataWithPermissionService) {
        this.documentRepository = documentRepository;
        this.digitalDocsSignature = digitalDocsSignature;
        this.digitalSignatureService = digitalSignatureService;
        this.documentDataWithPermissionService = documentDataWithPermissionService;
    }
//    @PostMapping("/sign-document")
//    public ResponseEntity<String> signDocument(@RequestBody DigitalSignatureDTO digitalSignatureDTO) {
//        try {
//            Long documentId = digitalSignatureDTO.getDocumentId();
//            String signerName = digitalSignatureDTO.getSignerName();
//
//            if (documentId == null || signerName == null || signerName.isEmpty()) {
//                return ResponseEntity.badRequest().body("documentId and signerName are required!");
//            }
//
//            // Retrieve document path using document ID
//            String documentPath = documentRepository.findPathById(documentId);
//            if (documentPath == null || documentPath.isEmpty()) {
//                return ResponseEntity.badRequest().body("Document path not found for the given ID");
//            }
//
//            // Read the existing document
//            Path originalPath = Paths.get(documentPath);
//            if (!Files.exists(originalPath)) {
//                return ResponseEntity.badRequest().body("Document does not exist at the specified path");
//            }
//
//            byte[] documentBytes = Files.readAllBytes(originalPath);
//
//            // Generate or retrieve key pair
//            KeyPair keyPair = digitalDocsSignature.getOrCreateKeyPair();
//            PrivateKey privateKey = keyPair.getPrivate();
//            PublicKey publicKey = keyPair.getPublic();
//            String publicKeyStr = Base64.getEncoder().encodeToString(publicKey.getEncoded());
//
//            // Sign the document with the private key
//            byte[] signedDocument = digitalDocsSignature.signDocumentWithStoredKey(
//                    documentBytes, originalPath.getFileName().toString(), signerName);
//
//            // Save the signed document to a new location
//            Path signedDocumentPath = Paths.get(originalPath.getParent().toString(), "signed_" + originalPath.getFileName().toString());
//            Files.write(signedDocumentPath, signedDocument);
//
//            // Save signed document details to the database
//            DocumentEntity signedDocumentEntity = new DocumentEntity();
//            signedDocumentEntity.setFilePath(signedDocumentPath.toString());
//            signedDocumentEntity.setSignerName(signerName);
//            signedDocumentEntity.setPublicKey(publicKeyStr);
//            documentRepository.save(signedDocumentEntity);
//
//            return ResponseEntity.ok("Document signed successfully and saved as a new document with ID: " + signedDocumentEntity.getId());
//
//        } catch (Exception e) {
//            return ResponseEntity.internalServerError().body("Error signing document: " + e.getMessage());
//        }
//    }



    @PostMapping("/sign-document")
    public ResponseEntity<String> signDocument(@RequestBody DigitalSignatureDTO digitalSignatureDTO) {
        try {
            Long documentId = digitalSignatureDTO.getDocumentId();
            String signerName = digitalSignatureDTO.getSignerName();
            Long folderId = digitalSignatureDTO.getFolderId();

            if (documentId == null || signerName == null || signerName.isEmpty() || folderId == null) {
                return ResponseEntity.badRequest().body("documentId, signerName, and folderId are required!");
            }

            // Retrieve document path using document ID
            String documentPath = documentRepository.findPathById(documentId);
            if (documentPath == null || documentPath.isEmpty()) {
                return ResponseEntity.badRequest().body("Document path not found for the given ID");
            }

            // Read the existing document
            Path originalPath = Paths.get(documentPath);
            if (!Files.exists(originalPath)) {
                return ResponseEntity.badRequest().body("Document does not exist at the specified path");
            }

            byte[] documentBytes = Files.readAllBytes(originalPath);

            // Generate or retrieve key pair
            KeyPair keyPair = digitalDocsSignature.getOrCreateKeyPair();
            PrivateKey privateKey = keyPair.getPrivate();
            PublicKey publicKey = keyPair.getPublic();
            String publicKeyStr = Base64.getEncoder().encodeToString(publicKey.getEncoded());

            // Sign the document with the private key
            byte[] signedDocument = digitalDocsSignature.signDocumentWithStoredKey(
                    documentBytes, originalPath.getFileName().toString(), signerName);

            // Convert signed document to MultipartFile with content type
            String contentType = Files.probeContentType(originalPath);
            MultipartFile signedMultipartFile = new ByteArrayMultipartFile(
                    signedDocument, "signed_" + originalPath.getFileName().toString(), contentType);

            // Save the signed document using saveFile method
            DocumentResponseDto responseDto = documentDataWithPermissionService.saveFile(signedMultipartFile, folderId);

            return ResponseEntity.ok("Document signed successfully and saved as a new document with ID: " + responseDto.getId());

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error signing document: " + e.getMessage());
        }
    }

    @PostMapping("/verify-signature")
    public ResponseEntity<String> verifySignature(@RequestBody Map<String, String> request) {
        try {
            String document = request.get("document");
            String signature = request.get("signature");
            String publicKeyStr = request.get("publicKey");

            if (document == null || signature == null || publicKeyStr == null) {
                return ResponseEntity.badRequest().body("Missing required fields: document, signature, publicKey");
            }

            // Convert Base64 encoded public key string back to PublicKey object
            PublicKey publicKey = digitalSignatureService.getPublicKeyFromString(publicKeyStr);

            boolean isValid = digitalSignatureService.verifySignature(document, signature, publicKey);
            return ResponseEntity.ok(isValid ? "Signature is valid" : "Signature verification failed");

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error verifying signature: " + e.getMessage());
        }
    }
}

