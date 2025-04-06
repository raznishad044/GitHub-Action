package com.mct.dms.services.digitalSignture;

import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.StampingProperties;
import com.itextpdf.kernel.pdf.WriterProperties;
import com.itextpdf.signatures.*;
import com.mct.dms.dto.digitalSignature.SignatureVerificationResponse;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.FolderRepository;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.services.loggedInUserResolver.UserResolverService;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;

import javax.crypto.Cipher;
import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.*;
import java.security.cert.Certificate;
import java.time.LocalDateTime;
import java.util.*;


@Slf4j
@Service
public class DigitalSignatureUsingJKS {


    @Autowired
    private UserResolverService userResolverService;



    @Value("${keystore.path}")
    private String keystorePath;

    @Value("${keystore.password}")
    private String keystorePassword;

    @Value("${key.alias}")
    private String keyAlias;

    @Value("${key.password}")
    private String keyPassword;

    @Value("${files.storage}") // External storage path like E:/E/documents/
    private String baseFolderPath;

    private final DocumentRepository documentRepository;
    private final FolderRepository folderRepository;
    private final DigitalDocsSignature digitalDocsSignature;
    private final UserRepository userRepository;

    public DigitalSignatureUsingJKS(DocumentRepository documentRepository,
                                    FolderRepository folderRepository,
                                    DigitalDocsSignature digitalDocsSignature, UserRepository userRepository) {
        this.documentRepository = documentRepository;
        this.folderRepository = folderRepository;
        this.digitalDocsSignature = digitalDocsSignature;
        this.userRepository = userRepository;
    }

    public Map<String, String> signDocument(Long documentId, String signerName, Long folderId) throws Exception {
        DocumentEntity existingDocument = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("⚠️ Document not found for ID: " + documentId));

        Path originalPath = Paths.get(existingDocument.getFilePath());
        if (!Files.exists(originalPath)) {
            throw new RuntimeException("⚠️ Document not found at: " + originalPath);
        }

        PrivateKey privateKey = getPrivateKeyFromJKS();
        Certificate[] certificateChain = getCertificateChainFromJKS();

        Path signedFilePath = Paths.get(baseFolderPath, "Signed_" + originalPath.getFileName());

        signPdf(originalPath.toString(), signedFilePath.toString(), privateKey, certificateChain, signerName);

        // ✅ Generate hash for the signed document
        String hash = digitalDocsSignature.generateDocumentHash(signedFilePath.toString());

//        // Retrieve the logged-in user
//        String username = getLoggedInUsername();
//        User user = userRepository.findByEmailIgnoreCase(username)
//                .orElseThrow(() -> new RuntimeException("User not found for email: " + username));


        User user = userResolverService.resolveCurrentUser();


        DocumentEntity signedDocument = new DocumentEntity();
        signedDocument.setFileName("Signed_" + existingDocument.getFileName());
        signedDocument.setFilePath(signedFilePath.toString());
        signedDocument.setVersion(incrementVersions(existingDocument.getVersion()));
        signedDocument.setCreatedBy(getLoggedInUsername());
        signedDocument.setCreatedDate(new Date());
        signedDocument.setUser(user);
        // Fetch the Folder entity from the database using the folderId
        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new RuntimeException("Folder not found for ID: " + folderId));

        signedDocument.setFolder(folder); // Now set the Folder entity
        signedDocument.setDocumentHash(hash);

        documentRepository.save(signedDocument);

        // ✅ Return both file path and hash in response map
        Map<String, String> result = new HashMap<>();
        result.put("filePath", signedFilePath.toString());
        result.put("hash", hash);

        return result;
    }


    private void signPdf(String src, String dest, PrivateKey pk, Certificate[] chain, String signerName) throws Exception {
        File signedFile = new File(dest);
        if (!signedFile.getParentFile().exists()) {
            signedFile.getParentFile().mkdirs();
        }

        PdfReader reader = new PdfReader(src);
        PdfSigner signer = new PdfSigner(reader, new FileOutputStream(signedFile), new StampingProperties().useAppendMode());

        signer.setFieldName("Signature1");

        IExternalSignature pks = new PrivateKeySignature(pk, DigestAlgorithms.SHA256, "BC");
        IExternalDigest digest = new BouncyCastleDigest();

        signer.signDetached(digest, pks, chain, null, null, null, 0, PdfSigner.CryptoStandard.CMS);
    }



    public boolean verifySignature(Long documentId) throws Exception {
        DocumentEntity signedDocument = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Signed Document not found for ID: " + documentId));

        String signedPath = signedDocument.getFilePath();
        if (signedPath == null || signedPath.isEmpty()) {
            throw new RuntimeException("Signed document path is missing");
        }

        // Step 1: Check if the document hash matches the stored hash
        String currentHash = digitalDocsSignature.generateDocumentHash(signedPath);
        if (!signedDocument.getDocumentHash().equals(currentHash)) {
            throw new RuntimeException("Document has been modified! Verification failed.");
        }

        // Step 2: Verify the embedded PDF signature
        return digitalDocsSignature.verifyEmbeddedPdfSignature(signedPath);
    }




    private PrivateKey getPrivateKeyFromJKS() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("JKS");
        try (FileInputStream fis = new FileInputStream(keystorePath)) {
            keyStore.load(fis, keystorePassword.toCharArray());
        }

        Key key = keyStore.getKey(keyAlias, keyPassword.toCharArray());
        if (!(key instanceof PrivateKey)) {
            throw new RuntimeException("Private key not found in keystore");
        }
        return (PrivateKey) key;
    }

    private PublicKey getPublicKeyFromJKS() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("JKS");
        try (FileInputStream fis = new FileInputStream(keystorePath)) {
            keyStore.load(fis, keystorePassword.toCharArray());
        }

        Certificate cert = keyStore.getCertificate(keyAlias);
        if (cert == null) {
            throw new RuntimeException("Certificate not found in keystore");
        }
        return cert.getPublicKey();
    }

    private Certificate[] getCertificateChainFromJKS() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("JKS");
        try (FileInputStream fis = new FileInputStream(keystorePath)) {
            keyStore.load(fis, keystorePassword.toCharArray());
        }

        Certificate[] chain = keyStore.getCertificateChain(keyAlias);
        if (chain == null) {
            throw new RuntimeException("Certificate chain not found for alias: " + keyAlias);
        }
        return chain;
    }

    private BigDecimal incrementVersions(BigDecimal currentVersion) {
        return currentVersion.add(BigDecimal.valueOf(0.1));
    }

    private String getLoggedInUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getName();
    }






    //    // Method to check if the file is a valid PDF
//    private boolean isValidPdf(String filePath) {
//        try (FileInputStream fis = new FileInputStream(filePath)) {
//            byte[] header = new byte[4];
//            fis.read(header);
//            return new String(header, StandardCharsets.US_ASCII).startsWith("%PDF");
//        } catch (IOException e) {
//            return false;
//        }
//    }



    // 🔹 Sign Document using documentId
//    public String signDocument(Long documentId, String signerName, Long folderId) throws Exception {
//        String createdBy = getLoggedInUsername();
//
//        // Retrieve the document
//        DocumentEntity existingDocument = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Document not found for ID: " + documentId));
//
//        Path originalPath = Paths.get(existingDocument.getFilePath());
//        if (!Files.exists(originalPath)) {
//            throw new RuntimeException("Document not found at the specified path");
//        }
//
//        byte[] documentBytes = Files.readAllBytes(originalPath);
//
//        // Load Private Key from JKS
//        PrivateKey privateKey = getPrivateKeyFromJKS();
//
//        // Generate SHA-256 hash of document
//        MessageDigest md = MessageDigest.getInstance("SHA-256");
//        byte[] documentHash = md.digest(documentBytes);
//
//        // Encrypt hash using RSA private key
//        Cipher cipher = Cipher.getInstance("RSA");
//        cipher.init(Cipher.ENCRYPT_MODE, privateKey);
//        byte[] signatureBytes = cipher.doFinal(documentHash);
//
//        // Ensure directory exists
//        Files.createDirectories(Paths.get(baseFolderPath));
//
//        // Generate new version number
//        BigDecimal newVersion = incrementVersions(existingDocument.getVersion());
//        Path signedFilePath = Paths.get(baseFolderPath, "Signed_" + originalPath.getFileName().toString());
//        Path signaturePath = Paths.get(baseFolderPath, "Signature_" + originalPath.getFileName().toString() + ".sig");
//
//        // Save signed document
//        Files.write(signedFilePath, documentBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
//        Files.write(signaturePath, signatureBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
//
//        // Retrieve Folder entity
//        Folder folder = folderRepository.findById(folderId)
//                .orElseThrow(() -> new RuntimeException("Folder not found for ID: " + folderId));
//
//        // Save signed document entry in the database
//        DocumentEntity signedDocumentEntity = new DocumentEntity();
//        signedDocumentEntity.setFileName("signed_" + existingDocument.getFileName());
//        signedDocumentEntity.setFilePath(signedFilePath.toString());
//        signedDocumentEntity.setVersion(newVersion);
//        signedDocumentEntity.setFolder(folder);
//        signedDocumentEntity.setCreatedDate(new Date());
//        signedDocumentEntity.setCreatedBy(createdBy);
//
//        documentRepository.save(signedDocumentEntity);
//
//        return "Signed document saved at: " + signedFilePath.toString() +
//                "\nSignature saved at: " + signaturePath.toString();
//    }



}
