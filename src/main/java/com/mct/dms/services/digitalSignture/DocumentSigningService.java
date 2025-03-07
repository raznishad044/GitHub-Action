//package com.mct.dms.services.digitalSignture;
//
//import com.mct.dms.entities.DocumentEntity;
//import com.mct.dms.repositories.DocumentRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.security.KeyPair;
//import java.security.PrivateKey;
//import java.security.PublicKey;
//import java.util.Base64;
//
//@Service
//public class DocumentSigningService {
//
//    @Autowired
//    private DigitalSignatureService digitalSignatureService;
//
//    @Autowired
//    private DigitalDocsSignature digitalDocsSignature;
//
//    @Autowired
//    private DocumentRepository documentRepository;
//
//    public String signDocument(Long documentId, String privateKeyStr, String publicKeyStr, String signerName) throws Exception {
//        // Retrieve document path using document ID
//        String documentPath = documentRepository.findPathById(documentId);
//        if (documentPath == null || documentPath.isEmpty()) {
//            throw new IllegalArgumentException("Document path not found for the given ID");
//        }
//
//        // Read the existing document from the specified path
//        Path originalPath = Paths.get(documentPath);
//        if (!Files.exists(originalPath)) {
//            throw new IllegalArgumentException("Document does not exist at the specified path");
//        }
//
//        byte[] documentBytes = Files.readAllBytes(originalPath);
//
//        // Generate keys if not provided
//        PrivateKey privateKey;
//        PublicKey publicKey;
//        if (privateKeyStr == null || publicKeyStr == null) {
//            KeyPair keyPair = digitalSignatureService.generateKeyPairKeyPair();
//            privateKey = keyPair.getPrivate();
//            publicKey = keyPair.getPublic();
//            privateKeyStr = Base64.getEncoder().encodeToString(privateKey.getEncoded());
//            publicKeyStr = Base64.getEncoder().encodeToString(publicKey.getEncoded());
//        } else {
//            privateKey = digitalSignatureService.getPrivateKeyFromString(privateKeyStr);
//            publicKey = digitalSignatureService.getPublicKeyFromString(publicKeyStr);
//        }
//
//        // Sign the document with the private key and signer name
//        byte[] signedDocument = digitalDocsSignature.signDocument(documentBytes, privateKey, originalPath.getFileName().toString(), signerName);
//
//        // Define the path for the signed document
//        Path signedDocumentPath = Paths.get(originalPath.getParent().toString(), "signed_" + originalPath.getFileName().toString());
//
//        // Save the signed document to a new location
//        Files.write(signedDocumentPath, signedDocument);
//
//        // Generate a new document ID for the signed document and save it in the database
//        DocumentEntity signedDocumentEntity = new DocumentEntity();
//        signedDocumentEntity.setPath(signedDocumentPath.toString());
//        signedDocumentEntity.setSignerName(signerName);
//        signedDocumentEntity.setPublicKey(publicKeyStr);
//        documentRepository.save(signedDocumentEntity);
//
//        return "Document signed successfully and saved as a new document with ID: " + signedDocumentEntity.getId();
//    }
//}
