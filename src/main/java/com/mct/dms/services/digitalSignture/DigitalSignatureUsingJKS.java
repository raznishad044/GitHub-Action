

package com.mct.dms.services.digitalSignture;

import com.itextpdf.kernel.pdf.*;
import com.itextpdf.signatures.*;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.FolderRepository;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.services.loggedInUserResolver.UserResolverService;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.usermodel.Range;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.Key;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.Certificate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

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

        String fileExtension = getFileExtension(originalPath.toString()).toLowerCase();
        String versionSuffix = "v" + existingDocument.getVersion().toString();
        Path signedFilePath = Paths.get(baseFolderPath, "Signed_" + versionSuffix + "_" + originalPath.getFileName());

        PrivateKey privateKey = getPrivateKeyFromJKS();
        Certificate[] certificateChain = getCertificateChainFromJKS();

        // Sign the document based on its type
        switch (fileExtension) {
            case "pdf":
                signPdf(originalPath.toString(), signedFilePath.toString(), privateKey, certificateChain, signerName);
                break;
            case "docx":
                signDocx(originalPath.toString(), signedFilePath.toString(), signerName);
                break;
            case "doc":
                signDoc(originalPath.toString(), signedFilePath.toString(), signerName);
                break;
            case "xlsx":
                signXlsx(originalPath.toString(), signedFilePath.toString(), signerName);
                break;
            case "csv":
                signCsv(originalPath.toString(), signedFilePath.toString(), signerName);
                break;
            default:
                throw new IllegalArgumentException("Unsupported file format: " + fileExtension);
        }

        // ✅ Generate hash for the signed document
        String hash = digitalDocsSignature.generateDocumentHash(signedFilePath.toString());

        User user = userResolverService.resolveCurrentUser();

        DocumentEntity signedDocument = new DocumentEntity();
        signedDocument.setFileName("Signed_" + versionSuffix + "_" + existingDocument.getFileName());
        signedDocument.setFilePath(signedFilePath.toString());
        signedDocument.setVersion(existingDocument.getVersion()); // Keep the same version for signed document
        signedDocument.setCreatedBy(getLoggedInUsername());
        signedDocument.setCreatedDate(LocalDateTime.now());
        signedDocument.setUser(user);

        Folder folder = folderRepository.findById(folderId)
                .orElseThrow(() -> new RuntimeException("Folder not found for ID: " + folderId));

        signedDocument.setFolder(folder);
        signedDocument.setDocumentHash(hash);

        existingDocument.setVersion(incrementVersions(existingDocument.getVersion()));
        documentRepository.save(signedDocument);

        // Make the signed document immutable
        makeFileImmutable(signedFilePath);

        // Log the file paths
        log.info("Signed file path: " + signedFilePath);
        log.info("Original file path: " + originalPath);

        // ✅ Return both file path and hash in response map
        Map<String, String> result = new HashMap<>();
        result.put("filePath", signedFilePath.toString());
        result.put("hash", hash);

        return result;
    }

    private String getFileExtension(String filename) {
        int lastIndex = filename.lastIndexOf('.');
        return (lastIndex == -1) ? "" : filename.substring(lastIndex + 1);
    }

    private void signDocx(String src, String dest, String signerName) throws Exception {
        try (XWPFDocument document = new XWPFDocument(new FileInputStream(src));
             FileOutputStream out = new FileOutputStream(dest)) {
            XWPFParagraph signatureParagraph = document.createParagraph();
            XWPFRun signatureRun = signatureParagraph.createRun();
            String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String signatureText = "Signed by: " + signerName + " on " + date;
            signatureRun.setText(signatureText);
            signatureRun.setFontFamily("Courier");
            signatureRun.setFontSize(12);
            signatureRun.setBold(true);
            document.write(out);
        }
    }

    private void signDoc(String src, String dest, String signerName) throws Exception {
        try (HWPFDocument document = new HWPFDocument(new FileInputStream(src));
             FileOutputStream out = new FileOutputStream(dest)) {
            Range range = document.getRange();
            String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String signatureText = "Signed by: " + signerName + " on " + date;
            range.insertAfter("\n" + signatureText);
            document.write(out);
        }
    }

    private void signXlsx(String src, String dest, String signerName) throws Exception {
        try (Workbook workbook = new XSSFWorkbook(new FileInputStream(src));
             FileOutputStream out = new FileOutputStream(dest)) {
            Sheet sheet = workbook.getSheetAt(0);
            Row row = sheet.createRow(sheet.getLastRowNum() + 1);
            Cell cell = row.createCell(0);
            String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String signatureText = "Signed by: " + signerName + " on " + date;
            cell.setCellValue(signatureText);
            workbook.write(out);
        }
    }

    private void signCsv(String src, String dest, String signerName) throws Exception {
        try (BufferedReader reader = new BufferedReader(new FileReader(src));
             BufferedWriter writer = new BufferedWriter(new FileWriter(dest))) {
            String line;
            while ((line = reader.readLine()) != null) {
                writer.write(line);
                writer.newLine();
            }
            String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String signatureText = "Signed by: " + signerName + " on " + date;
            writer.write(signatureText);
            writer.newLine();
        }
    }

    private void makeFileImmutable(Path filePath) throws IOException {
        File file = filePath.toFile();
        if (!file.setReadOnly()) {
            throw new IOException("Failed to set file as read-only: " + filePath);
        }
    }

    private void signPdf(String src, String dest, PrivateKey pk, Certificate[] chain, String signerName) throws Exception {
        File signedFile = new File(dest);
        if (!signedFile.getParentFile().exists()) {
            signedFile.getParentFile().mkdirs();
        }

        try (PdfReader reader = new PdfReader(src);
             PdfWriter writer = new PdfWriter(new FileOutputStream(signedFile), new WriterProperties().setStandardEncryption(
                     null, null, EncryptionConstants.ALLOW_PRINTING, EncryptionConstants.ENCRYPTION_AES_128))) {

            PdfSigner signer = new PdfSigner(reader, writer, new StampingProperties().useAppendMode());

            signer.setFieldName("Signature1");

            IExternalSignature pks = new PrivateKeySignature(pk, DigestAlgorithms.SHA256, "BC");
            IExternalDigest digest = new BouncyCastleDigest();

            PdfSigner.CryptoStandard subfilter = PdfSigner.CryptoStandard.CMS;
            PdfSignatureAppearance appearance = signer.getSignatureAppearance();
            appearance.setReason("Document signed by " + signerName);
            appearance.setLocation("Location");
            appearance.setReuseAppearance(false);

            signer.signDetached(digest, pks, chain, null, null, null, 0, subfilter);
        } catch (FileNotFoundException e) {
            log.error("File not found or access denied: " + dest, e);
            throw new RuntimeException("Failed to sign PDF due to file access issues", e);
        } catch (Exception e) {
            log.error("Error during PDF signing: ", e);
            throw new RuntimeException("Failed to sign PDF", e);
        }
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
        if (getFileExtension(signedPath).equalsIgnoreCase("pdf")) {
            return digitalDocsSignature.verifyEmbeddedPdfSignature(signedPath);
        } else {
            // For non-PDF documents, we assume the signature is valid if the hash matches
            return true;
        }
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
}



//package com.mct.dms.services.digitalSignture;
//import com.itextpdf.kernel.pdf.*;
//import com.itextpdf.signatures.*;
//import com.mct.dms.entities.DocumentEntity;
//import com.mct.dms.entities.Folder;
//import com.mct.dms.entities.User;
//import com.mct.dms.repositories.DocumentRepository;
//import com.mct.dms.repositories.FolderRepository;
//import com.mct.dms.repositories.UserRepository;
//import com.mct.dms.services.loggedInUserResolver.UserResolverService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Service;
//
//import java.io.*;
//import java.math.BigDecimal;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.security.Key;
//import java.security.KeyStore;
//import java.security.PrivateKey;
//import java.security.PublicKey;
//import java.security.cert.Certificate;
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.Map;
//
//
//
//@Slf4j
//@Service
//public class DigitalSignatureUsingJKS {
//
//    @Autowired
//    private UserResolverService userResolverService;
//
//    @Value("${keystore.path}")
//    private String keystorePath;
//
//    @Value("${keystore.password}")
//    private String keystorePassword;
//
//    @Value("${key.alias}")
//    private String keyAlias;
//
//    @Value("${key.password}")
//    private String keyPassword;
//
//    @Value("${files.storage}") // External storage path like E:/E/documents/
//    private String baseFolderPath;
//
//    private final DocumentRepository documentRepository;
//    private final FolderRepository folderRepository;
//    private final DigitalDocsSignature digitalDocsSignature;
//    private final UserRepository userRepository;
//
//    public DigitalSignatureUsingJKS(DocumentRepository documentRepository,
//                                    FolderRepository folderRepository,
//                                    DigitalDocsSignature digitalDocsSignature, UserRepository userRepository) {
//        this.documentRepository = documentRepository;
//        this.folderRepository = folderRepository;
//        this.digitalDocsSignature = digitalDocsSignature;
//        this.userRepository = userRepository;
//    }
//
//    public Map<String, String> signDocument(Long documentId, String signerName, Long folderId) throws Exception {
//        DocumentEntity existingDocument = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("⚠️ Document not found for ID: " + documentId));
//
//        Path originalPath = Paths.get(existingDocument.getFilePath());
//        if (!Files.exists(originalPath)) {
//            throw new RuntimeException("⚠️ Document not found at: " + originalPath);
//        }
//
//                String fileExtension = getFileExtension(originalPath.toString()).toLowerCase();
//        Path signedFilePaths = Paths.get(baseFolderPath, "Signed_" + originalPath.getFileName());
//
//
//        PrivateKey privateKey = getPrivateKeyFromJKS();
//        Certificate[] certificateChain = getCertificateChainFromJKS();
//
//        // Sign the document based on its type
//        switch (fileExtension) {
//            case "pdf":
//                signPdf(originalPath.toString(), signedFilePath.toString(), privateKey, certificateChain, signerName);
//                break;
//            case "docx":
//            case "doc":
//            case "xlsx":
//                signOfficeDocument(originalPath.toString(), signedFilePath.toString(), privateKey, signerName);
//                break;
//            default:
//                throw new IllegalArgumentException("Unsupported file format: " + fileExtension);
//        }
//
//        // Append version suffix to the signed file name
//        String versionSuffix = "v" + existingDocument.getVersion().toString();
//        Path signedFilePath = Paths.get(baseFolderPath, "Signed_" + versionSuffix + "_" + originalPath.getFileName());
//
//        signPdf(originalPath.toString(), signedFilePath.toString(), privateKey, certificateChain, signerName);
//
//        // ✅ Generate hash for the signed document
//        String hash = digitalDocsSignature.generateDocumentHash(signedFilePath.toString());
//
//        User user = userResolverService.resolveCurrentUser();
//
//        DocumentEntity signedDocument = new DocumentEntity();
//        signedDocument.setFileName("Signed_" + versionSuffix + "_" + existingDocument.getFileName());
//        signedDocument.setFilePath(signedFilePath.toString());
//        signedDocument.setVersion(existingDocument.getVersion()); // Keep the same version for signed document
//        signedDocument.setCreatedBy(getLoggedInUsername());
//        signedDocument.setCreatedDate(LocalDateTime.now());
//        signedDocument.setUser(user);
//
//        Folder folder = folderRepository.findById(folderId)
//                .orElseThrow(() -> new RuntimeException("Folder not found for ID: " + folderId));
//
//        signedDocument.setFolder(folder);
//        signedDocument.setDocumentHash(hash);
//
//        existingDocument.setVersion(incrementVersions(existingDocument.getVersion()));
//        documentRepository.save(signedDocument);
//
//        // Make the signed document immutable
//        makeFileImmutable(signedFilePath);
////
////        // Log the file paths
//        log.info("Signed file path: " + signedFilePath);
//        log.info("Original file path: " + originalPath);
//
//        // ✅ Return both file path and hash in response map
//        Map<String, String> result = new HashMap<>();
//        result.put("filePath", signedFilePath.toString());
//        result.put("hash", hash);
//
//        return result;
//    }
//
//    private String getFileExtension(String filename) {
//        int lastIndex = filename.lastIndexOf('.');
//        return (lastIndex == -1) ? "" : filename.substring(lastIndex + 1);
//    }
//
//    private void signOfficeDocument(String src, String dest, PrivateKey pk, String signerName) throws Exception {
//        // Implement logic to sign DOCX, DOC, and XLSX files
//        // This could involve adding metadata or using a library that supports signing these formats
//        // For demonstration, we'll just copy the file
//        Files.copy(Paths.get(src), Paths.get(dest));
//        log.info("Signed office document: " + dest);
//    }
//
//    private void makeFileImmutable(Path filePath) throws IOException {
//        File file = filePath.toFile();
//        if (!file.setReadOnly()) {
//            throw new IOException("Failed to set file as read-only: " + filePath);
//        }
//    }
//
//    private void signPdf(String src, String dest, PrivateKey pk, Certificate[] chain, String signerName) throws Exception {
//        File signedFile = new File(dest);
//        if (!signedFile.getParentFile().exists()) {
//            signedFile.getParentFile().mkdirs();
//        }
//
//        try (PdfReader reader = new PdfReader(src);
//             PdfWriter writer = new PdfWriter(new FileOutputStream(signedFile), new WriterProperties().setStandardEncryption(
//                     null, null, EncryptionConstants.ALLOW_PRINTING, EncryptionConstants.ENCRYPTION_AES_128))) {
//
//            PdfSigner signer = new PdfSigner(reader, writer, new StampingProperties().useAppendMode());
//
//            signer.setFieldName("Signature1");
//
//            IExternalSignature pks = new PrivateKeySignature(pk, DigestAlgorithms.SHA256, "BC");
//            IExternalDigest digest = new BouncyCastleDigest();
//
//            PdfSigner.CryptoStandard subfilter = PdfSigner.CryptoStandard.CMS;
//            PdfSignatureAppearance appearance = signer.getSignatureAppearance();
//            appearance.setReason("Document signed by " + signerName);
//            appearance.setLocation("Location");
//            appearance.setReuseAppearance(false);
//
//            signer.signDetached(digest, pks, chain, null, null, null, 0, subfilter);
//        } catch (FileNotFoundException e) {
//            log.error("File not found or access denied: " + dest, e);
//            throw new RuntimeException("Failed to sign PDF due to file access issues", e);
//        } catch (Exception e) {
//            log.error("Error during PDF signing: ", e);
//            throw new RuntimeException("Failed to sign PDF", e);
//        }
//    }
//
//    public boolean verifySignature(Long documentId) throws Exception {
//        DocumentEntity signedDocument = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Signed Document not found for ID: " + documentId));
//
//        String signedPath = signedDocument.getFilePath();
//        if (signedPath == null || signedPath.isEmpty()) {
//            throw new RuntimeException("Signed document path is missing");
//        }
//
//        // Step 1: Check if the document hash matches the stored hash
//        String currentHash = digitalDocsSignature.generateDocumentHash(signedPath);
//        if (!signedDocument.getDocumentHash().equals(currentHash)) {
//            throw new RuntimeException("Document has been modified! Verification failed.");
//        }
//
//        // Step 2: Verify the embedded PDF signature
//        return digitalDocsSignature.verifyEmbeddedPdfSignature(signedPath);
//    }
//
//    private PrivateKey getPrivateKeyFromJKS() throws Exception {
//        KeyStore keyStore = KeyStore.getInstance("JKS");
//        try (FileInputStream fis = new FileInputStream(keystorePath)) {
//            keyStore.load(fis, keystorePassword.toCharArray());
//        }
//
//        Key key = keyStore.getKey(keyAlias, keyPassword.toCharArray());
//        if (!(key instanceof PrivateKey)) {
//            throw new RuntimeException("Private key not found in keystore");
//        }
//        return (PrivateKey) key;
//    }
//
//    private PublicKey getPublicKeyFromJKS() throws Exception {
//        KeyStore keyStore = KeyStore.getInstance("JKS");
//        try (FileInputStream fis = new FileInputStream(keystorePath)) {
//            keyStore.load(fis, keystorePassword.toCharArray());
//        }
//
//        Certificate cert = keyStore.getCertificate(keyAlias);
//        if (cert == null) {
//            throw new RuntimeException("Certificate not found in keystore");
//        }
//        return cert.getPublicKey();
//    }
//
//    private Certificate[] getCertificateChainFromJKS() throws Exception {
//        KeyStore keyStore = KeyStore.getInstance("JKS");
//        try (FileInputStream fis = new FileInputStream(keystorePath)) {
//            keyStore.load(fis, keystorePassword.toCharArray());
//        }
//
//        Certificate[] chain = keyStore.getCertificateChain(keyAlias);
//        if (chain == null) {
//            throw new RuntimeException("Certificate chain not found for alias: " + keyAlias);
//        }
//        return chain;
//    }
//
//    private BigDecimal incrementVersions(BigDecimal currentVersion) {
//        return currentVersion.add(BigDecimal.valueOf(0.1));
//    }
//
//    private String getLoggedInUsername() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        return authentication.getName();
//    }
//}

//@Slf4j
//@Service
//public class DigitalSignatureUsingJKS {
//
//    @Autowired
//    private UserResolverService userResolverService;
//
//    @Value("${keystore.path}")
//    private String keystorePath;
//
//    @Value("${keystore.password}")
//    private String keystorePassword;
//
//    @Value("${key.alias}")
//    private String keyAlias;
//
//    @Value("${key.password}")
//    private String keyPassword;
//
//    @Value("${files.storage}") // External storage path like E:/E/documents/
//    private String baseFolderPath;
//
//    private final DocumentRepository documentRepository;
//    private final FolderRepository folderRepository;
//    private final DigitalDocsSignature digitalDocsSignature;
//    private final UserRepository userRepository;
//
//    public DigitalSignatureUsingJKS(DocumentRepository documentRepository,
//                                    FolderRepository folderRepository,
//                                    DigitalDocsSignature digitalDocsSignature, UserRepository userRepository) {
//        this.documentRepository = documentRepository;
//        this.folderRepository = folderRepository;
//        this.digitalDocsSignature = digitalDocsSignature;
//        this.userRepository = userRepository;
//    }
//
//    public Map<String, String> signDocument(Long documentId, String signerName, Long folderId) throws Exception {
//        DocumentEntity existingDocument = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("⚠️ Document not found for ID: " + documentId));
//
//        Path originalPath = Paths.get(existingDocument.getFilePath());
//        if (!Files.exists(originalPath)) {
//            throw new RuntimeException("⚠️ Document not found at: " + originalPath);
//        }
//
//        log.info("Processing file at path: " + originalPath);
//
//        String fileExtension = getFileExtension(originalPath.toString()).toLowerCase();
//        Path signedFilePath = Paths.get(baseFolderPath, "Signed_" + originalPath.getFileName());
//
//        PrivateKey privateKey = getPrivateKeyFromJKS();
//        Certificate[] certificateChain = getCertificateChainFromJKS();
//
//        // Sign the document based on its type
//        switch (fileExtension) {
//            case "pdf":
//                signPdf(originalPath.toString(), signedFilePath.toString(), privateKey, certificateChain, signerName);
//                break;
//            case "docx":
//            case "doc":
//            case "xlsx":
//                signOfficeDocument(originalPath.toString(), signedFilePath.toString(), privateKey, signerName);
//                break;
//            default:
//                throw new IllegalArgumentException("Unsupported file format: " + fileExtension);
//        }
//
//        // ✅ Generate hash for the signed document
//        String hash = digitalDocsSignature.generateDocumentHash(signedFilePath.toString());
//
//        User user = userResolverService.resolveCurrentUser();
//
//        // Save the signed document with the same version as the original
//        DocumentEntity signedDocument = new DocumentEntity();
//        signedDocument.setFileName("Signed_" + existingDocument.getFileName());
//        signedDocument.setFilePath(signedFilePath.toString());
//        signedDocument.setVersion(existingDocument.getVersion()); // Keep the same version for signed document
//        signedDocument.setCreatedBy(getLoggedInUsername());
//        signedDocument.setCreatedDate(LocalDateTime.now());
//        signedDocument.setUser(user);
//        Folder folder = folderRepository.findById(folderId)
//                .orElseThrow(() -> new RuntimeException("Folder not found for ID: " + folderId));
//
//        signedDocument.setFolder(folder);
//        signedDocument.setDocumentHash(hash);
//
//        documentRepository.save(signedDocument);
//
//        // Increment the original document version
//        existingDocument.setVersion(incrementVersions(existingDocument.getVersion()));
//        documentRepository.save(existingDocument);
//
//        // Make the signed document immutable
//        makeFileImmutable(signedFilePath);
//
//        // Log the file paths
//        log.info("Signed file path: " + signedFilePath);
//        log.info("Original file path: " + originalPath);
//
//        // ✅ Return both file paths and hash in response map
//        Map<String, String> result = new HashMap<>();
//        result.put("signedFilePath", signedFilePath.toString());
//        result.put("originalFilePath", originalPath.toString());
//        result.put("hash", hash);
//
//        return result;
//    }
//
//    private String getFileExtension(String filename) {
//        int lastIndex = filename.lastIndexOf('.');
//        return (lastIndex == -1) ? "" : filename.substring(lastIndex + 1);
//    }
//
//    private void signOfficeDocument(String src, String dest, PrivateKey pk, String signerName) throws Exception {
//        // Implement logic to sign DOCX, DOC, and XLSX files
//        // This could involve adding metadata or using a library that supports signing these formats
//        // For demonstration, we'll just copy the file
//        Files.copy(Paths.get(src), Paths.get(dest));
//        log.info("Signed office document: " + dest);
//    }
//
//    private void makeFileImmutable(Path filePath) throws IOException {
//        File file = filePath.toFile();
//        if (!file.setReadOnly()) {
//            throw new IOException("Failed to set file as read-only: " + filePath);
//        }
//    }
//
//    private void signPdf(String src, String dest, PrivateKey pk, Certificate[] chain, String signerName) throws Exception {
//        File signedFile = new File(dest);
//        if (!signedFile.getParentFile().exists()) {
//            signedFile.getParentFile().mkdirs();
//        }
//
//        try (PdfReader reader = new PdfReader(src);
//             PdfWriter writer = new PdfWriter(new FileOutputStream(signedFile), new WriterProperties().setStandardEncryption(
//                     null, null, EncryptionConstants.ALLOW_PRINTING, EncryptionConstants.ENCRYPTION_AES_128))) {
//
//            PdfSigner signer = new PdfSigner(reader, writer, new StampingProperties().useAppendMode());
//
//            signer.setFieldName("Signature1");
//
//            IExternalSignature pks = new PrivateKeySignature(pk, DigestAlgorithms.SHA256, "BC");
//            IExternalDigest digest = new BouncyCastleDigest();
//
//            PdfSigner.CryptoStandard subfilter = PdfSigner.CryptoStandard.CMS;
//            PdfSignatureAppearance appearance = signer.getSignatureAppearance();
//            appearance.setReason("Document signed by " + signerName);
//            appearance.setLocation("Location");
//            appearance.setReuseAppearance(false);
//
//            signer.signDetached(digest, pks, chain, null, null, null, 0, subfilter);
//        } catch (FileNotFoundException e) {
//            log.error("File not found or access denied: " + dest, e);
//            throw new RuntimeException("Failed to sign PDF due to file access issues", e);
//        } catch (Exception e) {
//            log.error("Error during PDF signing: ", e);
//            throw new RuntimeException("Failed to sign PDF", e);
//        }
//    }
//
//    public boolean verifySignature(Long documentId) throws Exception {
//        DocumentEntity signedDocument = documentRepository.findById(documentId)
//                .orElseThrow(() -> new RuntimeException("Signed Document not found for ID: " + documentId));
//
//        String signedPath = signedDocument.getFilePath();
//        if (signedPath == null || signedPath.isEmpty()) {
//            throw new RuntimeException("Signed document path is missing");
//        }
//
//        // Step 1: Check if the document hash matches the stored hash
//        String currentHash = digitalDocsSignature.generateDocumentHash(signedPath);
//        if (!signedDocument.getDocumentHash().equals(currentHash)) {
//            throw new RuntimeException("Document has been modified! Verification failed.");
//        }
//
//        // Step 2: Verify the embedded PDF signature
//        return digitalDocsSignature.verifyEmbeddedPdfSignature(signedPath);
//    }
//
//    private PrivateKey getPrivateKeyFromJKS() throws Exception {
//        KeyStore keyStore = KeyStore.getInstance("JKS");
//        try (FileInputStream fis = new FileInputStream(keystorePath)) {
//            keyStore.load(fis, keystorePassword.toCharArray());
//        }
//
//        Key key = keyStore.getKey(keyAlias, keyPassword.toCharArray());
//        if (!(key instanceof PrivateKey)) {
//            throw new RuntimeException("Private key not found in keystore");
//        }
//        return (PrivateKey) key;
//    }
//
//    private PublicKey getPublicKeyFromJKS() throws Exception {
//        KeyStore keyStore = KeyStore.getInstance("JKS");
//        try (FileInputStream fis = new FileInputStream(keystorePath)) {
//            keyStore.load(fis, keystorePassword.toCharArray());
//        }
//
//        Certificate cert = keyStore.getCertificate(keyAlias);
//        if (cert == null) {
//            throw new RuntimeException("Certificate not found in keystore");
//        }
//        return cert.getPublicKey();
//    }
//
//    private Certificate[] getCertificateChainFromJKS() throws Exception {
//        KeyStore keyStore = KeyStore.getInstance("JKS");
//        try (FileInputStream fis = new FileInputStream(keystorePath)) {
//            keyStore.load(fis, keystorePassword.toCharArray());
//        }
//
//        Certificate[] chain = keyStore.getCertificateChain(keyAlias);
//        if (chain == null) {
//            throw new RuntimeException("Certificate chain not found for alias: " + keyAlias);
//        }
//        return chain;
//    }
//
//    private BigDecimal incrementVersions(BigDecimal currentVersion) {
//        return currentVersion.add(BigDecimal.valueOf(0.1));
//    }
//
//    private String getLoggedInUsername() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        return authentication.getName();
//    }
//}