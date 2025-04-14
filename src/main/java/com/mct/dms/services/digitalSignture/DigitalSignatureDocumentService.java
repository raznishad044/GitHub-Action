package com.mct.dms.services.digitalSignture;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.User;
import com.mct.dms.entities.digitalSignature.KeyPairEntity;
import com.mct.dms.enumerator.DocumentFormat;
import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.repositories.UserRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentInformation;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.openxmlformats.schemas.officeDocument.x2006.customProperties.CTProperty;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Service
public class DigitalSignatureDocumentService {

    private final UserRepository userRepository;
    private final DocumentRepository documentRepository;

    public DigitalSignatureDocumentService(UserRepository userRepository, DocumentRepository documentRepository) {
        this.userRepository = userRepository;
        this.documentRepository = documentRepository;
    }





    public File signDocument(Long userId, Long documentId) throws Exception {
        // ✅ Fetch the original document from the database using documentId
        DocumentEntity originalDocument = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Original document not found for ID: " + documentId));

        File documentFile = new File(originalDocument.getFilePath());

        if (!documentFile.exists() || !documentFile.canRead()) {
            throw new RuntimeException("Cannot read file: " + documentFile.getAbsolutePath());
        }

        DocumentFormat format = DocumentFormat.fromFilename(documentFile.getName());
        System.out.println("Document format detected: " + format);

        // ✅ Extract text content
        String documentContent = extractTextFromFile(documentFile, format);
        if (documentContent == null || documentContent.trim().isEmpty()) {
            System.out.println("🚨 DEBUG: Extracted text from document '" + documentFile.getAbsolutePath() + "' is EMPTY!");
            throw new RuntimeException("Failed to extract text from the document.");
        }

        // ✅ Fetch user and their private key
        User user = userRepository.findById(Math.toIntExact(userId))
                .orElseThrow(() -> new RuntimeException("User not found"));

        KeyPairEntity keyPair = user.getKeyPair();
        if (keyPair == null || keyPair.getPrivateKey() == null || keyPair.getPrivateKey().isEmpty()) {
            throw new RuntimeException("User does not have a valid private key!");
        }

        PrivateKey privateKey = decodePrivateKey(keyPair.getPrivateKey());

        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(documentContent.getBytes(StandardCharsets.UTF_8));

        byte[] digitalSignature = signature.sign();
        String encodedSignature = Base64.getEncoder().encodeToString(digitalSignature);

        // ✅ Generate new versioned file
        File signedFile = getNextVersionedFile(documentFile);

        // ✅ Embed signature based on document format
        switch (format) {
            case PDF:
                signedFile = embedSignatureInPDF(documentFile, encodedSignature);
                break;
            case DOCX:
                signedFile = embedSignatureInWord(documentFile, encodedSignature);
                break;
            case XLSX:
                signedFile = embedSignatureInExcel(documentFile, encodedSignature);
                break;
            default:
                throw new IllegalArgumentException("Unsupported file format: " + format);
        }

        // ✅ Save new signed document in the database
        DocumentEntity signedDocument = new DocumentEntity();
        signedDocument.setFilePath(signedFile.getAbsolutePath()); // Store new signed file path
        signedDocument.setOriginalDocument(originalDocument); // Link to original document
        signedDocument.setSigned(true); // Mark as signed

        // ✅ Save signed document in the database
        documentRepository.save(signedDocument);
        System.out.println("Signed Document Saved with ID: " + signedDocument.getId());

        return signedFile;
    }

    private File getNextVersionedFile(File originalFile) {
        String parentDir = originalFile.getParent();
        String baseName = originalFile.getName().replaceFirst("[.][^.]+$", ""); // Remove extension
        String extension = originalFile.getName().contains(".") ? originalFile.getName().substring(originalFile.getName().lastIndexOf(".")) : "";

        int version = 1;
        File newFile;

        do {
            newFile = new File(parentDir, baseName + "_v" + version + extension);
            version++;
        } while (newFile.exists());

        return newFile;
    }

    public boolean verifySignature(Long userId, Long documentId) throws Exception {
        // ✅ Retrieve the original document
        DocumentEntity originalDocument = documentRepository.findById(documentId)
                .orElseThrow(() -> new RuntimeException("Original document not found!"));

        // ✅ Fetch the latest signed version
        DocumentEntity signedDocument = documentRepository.findLatestSignedDocument(originalDocument.getId());

        if (signedDocument == null) {
            throw new RuntimeException("No signed version found for this document.");
        }

        File documentFile = new File(signedDocument.getFilePath());

        if (!documentFile.exists()) {
            throw new RuntimeException("Signed document file does not exist: " + documentFile.getAbsolutePath());
        }

        DocumentFormat format = DocumentFormat.fromFilename(documentFile.getName());
        String documentContent = extractTextFromFile(documentFile, format);



        if (documentContent == null || documentContent.trim().isEmpty()) {
            System.out.println("🚨 DEBUG: Extracted text from document '" + documentFile.getAbsolutePath() + "' is EMPTY!");
            throw new RuntimeException("Failed to extract text from the document.");
        }
        String embeddedSignature;
        switch (format) {
            case PDF:
                embeddedSignature = extractTextFromPDF(documentFile);
                break;
            case DOCX:
                embeddedSignature = extractSignatureFromWord(documentFile);
                break;
            case XLSX:
                embeddedSignature = extractSignatureFromExcel(documentFile);
                break;
            default:
                throw new IllegalArgumentException("Unsupported file format for verification: " + format);
        }

        if (embeddedSignature == null || embeddedSignature.isEmpty()) {
            throw new RuntimeException("No digital signature found inside the document!");
        }

        // ✅ Retrieve user's public key
        User user = userRepository.findById(Math.toIntExact(userId))
                .orElseThrow(() -> new RuntimeException("User not found"));
        PublicKey publicKey = decodePublicKey(user.getKeyPair().getPublicKey());

        // ✅ Verify the signature


        String embeddedSignatures = extractTextFromPDF(documentFile);
        if (embeddedSignatures != null) {
            embeddedSignature = embeddedSignatures.trim();
            System.out.println("Encoded Signature: " + embeddedSignatures);
        }
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initVerify(publicKey);
        signature.update(documentContent.getBytes(StandardCharsets.UTF_8));

        byte[] signatureBytes = Base64.getDecoder().decode(embeddedSignature);
        return signature.verify(signatureBytes);
    }


    // 🔹 Embed signature in PDF metadata
    private File embedSignatureInPDF(File pdfFile, String signature) throws IOException {
        File signedFile =  getNextVersionedFile(pdfFile);
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDDocumentInformation info = document.getDocumentInformation();
            info.setCustomMetadataValue("DigitalSignature", signature);
            document.save(signedFile);
        }
        return signedFile;
    }

    private String extractTextFromPDF(File pdfFile) throws IOException {
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFTextStripper pdfStripper = new PDFTextStripper();
            return pdfStripper.getText(document).trim();
        }
    }
    // 🔹 Embed signature in Word document
    private File embedSignatureInWord(File wordFile, String signature) throws Exception {
        File signedFile = getNextVersionedFile(wordFile);
        try (FileInputStream fis = new FileInputStream(wordFile);
             FileOutputStream fos = new FileOutputStream(signedFile);
             XWPFDocument document = new XWPFDocument(fis)) {
            document.getProperties().getCustomProperties().addProperty("DigitalSignature", signature);
            document.write(fos);
        }
        return signedFile;
    }

    private String extractSignatureFromWord(File wordFile) throws Exception {
        try (FileInputStream fis = new FileInputStream(wordFile);
             XWPFDocument document = new XWPFDocument(fis)) {
            StringBuilder text = new StringBuilder();

            // Fix: Use getText() instead of CTProperty
            document.getParagraphs().forEach(paragraph -> text.append(paragraph.getText()).append("\n"));

            return text.toString();
        }
    }


    // 🔹 Embed signature in Excel document
    private File embedSignatureInExcel(File excelFile, String signature) throws Exception {
        File signedFile = getNextVersionedFile(excelFile);
        try (FileInputStream fis = new FileInputStream(excelFile);
             FileOutputStream fos = new FileOutputStream(signedFile);
             XSSFWorkbook workbook = new XSSFWorkbook(fis)) {
            workbook.getProperties().getCustomProperties().addProperty("DigitalSignature", signature);
            workbook.write(fos);
        }
        return signedFile;
    }

    private String extractSignatureFromExcel(File excelFile) throws Exception {
        try (FileInputStream fis = new FileInputStream(excelFile);
             XSSFWorkbook workbook = new XSSFWorkbook(fis)) {

            // Get the custom property
            CTProperty property = workbook.getProperties().getCustomProperties().getProperty("DigitalSignature");

            // ✅ Extract the text value safely
            return (property != null && property.isSetLpwstr()) ? property.getLpwstr() : null;
        }
    }

    private PrivateKey decodePrivateKey(String base64PrivateKey) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64PrivateKey);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePrivate(keySpec);
    }

    private PublicKey decodePublicKey(String base64PublicKey) throws Exception {
        byte[] keyBytes = Base64.getDecoder().decode(base64PublicKey);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(keySpec);
    }

    private String extractTextFromFile(File file, DocumentFormat format) throws Exception {


        switch (format) {
            case PDF:
                return extractTextFromPDF(file);
            case DOCX:
                return extractSignatureFromWord(file);
            case XLSX:
                return extractSignatureFromExcel(file);
            default:
                throw new IllegalArgumentException("Unsupported file format: " + format);

        }


    }


    //    // ✅ SIGN DOCUMENT BASED ON FILE FORMAT ENUM
//    public String signDocument(Long userId, File documentFile) throws Exception {
//        if (!documentFile.exists() || !documentFile.canRead()) {
//            throw new RuntimeException("Cannot read file: " + documentFile.getAbsolutePath());
//        }
//
//        DocumentFormat format = DocumentFormat.fromFilename(documentFile.getName());
//        System.out.println("Document format detected: " + format);
//
//        // ✅ Extract content and check if it's empty
//        String documentContent = extractTextFromFile(documentFile, format);
//        if (documentContent == null || documentContent.trim().isEmpty()) {
//            throw new RuntimeException("Extracted document text is empty or null!");
//        }
//        System.out.println("Extracted Text: " + documentContent);
//
//        // ✅ Fetch user and ensure private key is valid
//        User user = userRepository.findById(Math.toIntExact(userId))
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//
//        KeyPairEntity keyPair = user.getKeyPair();
//        if (keyPair == null || keyPair.getPrivateKey() == null || keyPair.getPrivateKey().isEmpty()) {
//            throw new RuntimeException("User does not have a valid private key!");
//        }
//
//
//
//        PrivateKey privateKey = decodePrivateKey(keyPair.getPrivateKey());
//
//
//        Signature signature = Signature.getInstance("SHA256withRSA");
//        signature.initSign(privateKey);
//
//
//        if (documentContent == null) {
//            throw new RuntimeException("Error: Document content is null before signing!");
//        }
//
//        signature.update(documentContent.getBytes(StandardCharsets.UTF_8));
//
//        byte[] digitalSignature = signature.sign();
//        return Base64.getEncoder().encodeToString(digitalSignature);
//    }
//
//
//    public boolean verifySignature(Long userId, File documentFile, String signatureStr) throws Exception {
//
//        if (!documentFile.exists()) {
//            throw new RuntimeException("Document file does not exist: " + documentFile.getAbsolutePath());
//        }
//
//        // Detect format and extract text
//        DocumentFormat format = DocumentFormat.fromFilename(documentFile.getName());
//        String documentContent = extractTextFromFile(documentFile, format);
//        if (documentContent == null || documentContent.trim().isEmpty()) {
//            throw new RuntimeException("Failed to extract text from the document.");
//        }
//
//
//        User user = userRepository.findById(Math.toIntExact(userId))
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        // Decode public key
//        KeyPairEntity keyPair = user.getKeyPair();
//        if (keyPair == null || keyPair.getPublicKey() == null || keyPair.getPublicKey().isEmpty()) {
//            throw new RuntimeException("User does not have a valid public key!");
//        }
//        // Decode public key
//        PublicKey publicKey = decodePublicKey(keyPair.getPublicKey());
//
//
//        // Verify signature
//        Signature signature = Signature.getInstance("SHA256withRSA");
//        signature.initVerify(publicKey);
//        signature.update(documentContent.getBytes(StandardCharsets.UTF_8));
//
//        byte[] signatureBytes = Base64.getDecoder().decode(signatureStr);
//        return signature.verify(signatureBytes);
//    }
//
//    private String extractTextFromFile(File file, DocumentFormat format) throws Exception {
//        String extractedText = "";
//        switch (format) {
//            case PDF:
//                extractedText = extractTextFromPDF(file);
//                break;
//            case DOCX:
//            case DOTX:
//            case ODT:
//            case OTT:
//            case RTF:
//            case TXT:
//                extractedText = extractTextFromWord(file);
//                break;
//            case XLS:
//            case CSV:
//            case ODS:
//            case XLTX:
//            case OTS:
//            case XLSB:
//                extractedText = extractTextFromSpreadsheet(file);
//                break;
//            case PPTX:
//            case PPSX:
//            case POTX:
//                extractedText = extractTextFromPresentation(file);
//                break;
//            default:
//                throw new IllegalArgumentException("Unsupported file format: " + format);
//        }
//
//        // ✅ Log extracted content for debugging
//        System.out.println("Extracted Text: " + extractedText);
//
//        // ✅ Ensure extracted text is not null
//        if (extractedText == null || extractedText.trim().isEmpty()) {
//            throw new RuntimeException("Extracted text is empty for file: " + file.getAbsolutePath());
//        }
//        return extractedText;
//    }
//
//
//    // 🔹 Extract Text from PDF
//    private String extractTextFromPDF(File pdfFile) throws IOException {
//        try (PDDocument document = PDDocument.load(pdfFile)) {
//            return new PDFTextStripper().getText(document);
//        }
//    }
//
//    // 🔹 Extract Text from Word Documents
//    private String extractTextFromWord(File wordFile) throws Exception {
//        try (FileInputStream fis = new FileInputStream(wordFile);
//             XWPFDocument document = new XWPFDocument(fis)) {
//            StringBuilder text = new StringBuilder();
//            document.getParagraphs().forEach(paragraph -> text.append(paragraph.getText()).append("\n"));
//            return text.toString();
//        }
//    }
//
//    // 🔹 Extract Text from Excel, CSV, ODS
//    private String extractTextFromSpreadsheet(File sheetFile) throws Exception {
//        if (sheetFile.getName().endsWith(".csv")) {
//            try (CSVReader reader = new CSVReader(new FileReader(sheetFile))) {
//                StringBuilder content = new StringBuilder();
//                reader.forEach(row -> content.append(String.join(",", row)).append("\n"));
//                return content.toString();
//            }
//        } else {
//            Workbook workbook;
//            try (FileInputStream fis = new FileInputStream(sheetFile)) {
//                workbook = new XSSFWorkbook(fis);
//                StringBuilder text = new StringBuilder();
//                Sheet sheet = workbook.getSheetAt(0);
//                for (Row row : sheet) {
//                    for (Cell cell : row) {
//                        text.append(cell.toString()).append(" ");
//                    }
//                    text.append("\n");
//                }
//                return text.toString();
//            }
//        }
//    }
//
//    // 🔹 Extract Text from PowerPoint
//    private String extractTextFromPresentation(File pptFile) throws IOException {
//        try (FileInputStream fis = new FileInputStream(pptFile);
//             XMLSlideShow ppt = new XMLSlideShow(fis)) {
//            StringBuilder text = new StringBuilder();
//            for (XSLFSlide slide : ppt.getSlides()) {
//                text.append(slide.getTitle()).append("\n");
//            }
//            return text.toString();
//        }
//    }
//
//    // 🔹 Decode Base64-encoded Private Key
//    private PrivateKey decodePrivateKey(String base64PrivateKey) throws Exception {
//        byte[] keyBytes = Base64.getDecoder().decode(base64PrivateKey);
//        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
//        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
//        return keyFactory.generatePrivate(keySpec);
//    }
//
//    // 🔹 Decode Base64-encoded Public Key
//    private PublicKey decodePublicKey(String base64PublicKey) throws Exception {
//        byte[] keyBytes = Base64.getDecoder().decode(base64PublicKey);
//        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
//        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
//        return keyFactory.generatePublic(keySpec);
//    }
}
