package com.mct.dms.services.digitalSignture;

import com.itextpdf.io.source.ByteArrayOutputStream;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfReader;
import com.itextpdf.signatures.PdfPKCS7;
import com.itextpdf.signatures.SignatureUtil;
import com.mct.dms.entities.User;
import com.mct.dms.entities.digitalSignature.KeyPairEntity;
import com.mct.dms.repositories.UserRepository;
import com.mct.dms.repositories.digitalSignature.KeyPairRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.usermodel.Range;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xslf.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Optional;


@Service
public class DigitalDocsSignature {

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private KeyPairRepository keyPairRepository;

    // Retrieve or generate RSA key pair
    public KeyPair getOrCreateKeyPair(Long userId) throws Exception {
        Optional<KeyPairEntity> keyPairEntityOpt = keyPairRepository.findByUserId(userId); // Assuming a single key pair for simplicity
        if (!keyPairEntityOpt.isPresent()) {
            return generateAndSaveKeyPair();
        }
        KeyPairEntity keyPairEntity = keyPairEntityOpt.get();
        PrivateKey privateKey = getPrivateKeyFromString(keyPairEntity.getPrivateKey());
        PublicKey publicKey = getPublicKeyFromString(keyPairEntity.getPublicKey());
        return new KeyPair(publicKey, privateKey);
    }

    // Generate and save RSA key pair
    public KeyPair generateAndSaveKeyPair() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        KeyPair keyPair = keyPairGenerator.generateKeyPair();

        KeyPairEntity keyPairEntity = new KeyPairEntity();
        keyPairEntity.setPublicKey(Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded()));
        keyPairEntity.setPrivateKey(Base64.getEncoder().encodeToString(keyPair.getPrivate().getEncoded()));

        keyPairRepository.save(keyPairEntity);

        return keyPair;
    }

    // Sign PDF using Apache PDFBox
    public byte[] signPdfDocument(byte[] documentData, PrivateKey privateKey, String signerName) throws Exception {
        try (PDDocument document = PDDocument.load(new ByteArrayInputStream(documentData));
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            PDPage page = document.getPage(0);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page, PDPageContentStream.AppendMode.APPEND, true)) {
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
                float x = 100; // Adjust x position as needed
                float y = 100; // Adjust y position as needed

                // Start writing the signature text
                contentStream.beginText();
                contentStream.newLineAtOffset(x, y);
                String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

                // Create the signature text with name, date, and encoded private key
                String signatureText = "Signed by: " + signerName + " on " + date;
                contentStream.showText(signatureText);
                contentStream.endText();
            }

            document.save(outputStream);
            return outputStream.toByteArray();
        }
    }

    // Sign DOC/DOCX using Apache POI
    // Sign DOC/DOCX using Apache POI
    public byte[] signWordDocument(byte[] documentData, PrivateKey privateKey, String signerName, String fileExtension) throws Exception {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        if (fileExtension.equalsIgnoreCase("docx")) {
            try (XWPFDocument document = new XWPFDocument(new ByteArrayInputStream(documentData))) {
                XWPFParagraph signatureParagraph = document.createParagraph();
                XWPFRun signatureRun = signatureParagraph.createRun();
                String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                String signatureText = "Signed by: " + signerName + " on " + date;

                signatureRun.setFontFamily("Courier");
                signatureRun.setFontSize(12);
                signatureRun.setBold(true);
                signatureRun.setText(signatureText);

                document.write(outputStream);
            }
        } else if (fileExtension.equalsIgnoreCase("doc")) {
            try (HWPFDocument document = new HWPFDocument(new ByteArrayInputStream(documentData))) {
                Range range = document.getRange();
                String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
                String signatureText = "Signed by: " + signerName + " on " + date;

                range.insertAfter("\n" + signatureText); // Append signature at the end

                document.write(outputStream);
            }
        } else {
            throw new IllegalArgumentException("Unsupported Word document format: " + fileExtension);
        }

        return outputStream.toByteArray();
    }

    // Sign Excel document using Apache POI
    public byte[] signExcelDocument(byte[] documentData, PrivateKey privateKey, String signerName) throws Exception {
        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(documentData));
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.getSheetAt(0);
            Row row = sheet.createRow(sheet.getLastRowNum() + 1);
            Cell cell = row.createCell(0);

            // Get the current date
            String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

            // Prepare the signature text
            String signatureText = "Signed by: " + signerName + " on " + date;

            // Add the signature text to the Excel sheet
            cell.setCellValue(signatureText);

            // Write the signed document to output stream
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    // Sign PowerPoint document using Apache POI
    public byte[] signPowerPointDocument(byte[] documentData, PrivateKey privateKey, String signerName) throws Exception {
        try (XMLSlideShow ppt = new XMLSlideShow(new ByteArrayInputStream(documentData));
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            XSLFSlide slide = ppt.createSlide();
            XSLFTextBox textBox = slide.createTextBox();
            XSLFTextParagraph paragraph = textBox.addNewTextParagraph();
            XSLFTextRun run = paragraph.addNewTextRun();

            // Get the current date
            String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

            // Prepare the signature text
            String signatureText = "Signed by: " + signerName + " on " + date;

            // Add the signature text to the PowerPoint slide
            run.setText(signatureText);
            run.setFontSize(24.0);

            // Write the signed document to output stream
            ppt.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    // Sign any document (PDF, Word, Excel, PowerPoint)
    public byte[] signDocumentWithStoredKey(byte[] bytes, String originalFilename, String signerName) throws IOException, Exception {

        KeyPair keyPair = getOrCreateKeyPair(getLoggedInUserEmail());
        PrivateKey privateKey = keyPair.getPrivate();


        
        // Extract file extension and make it case-insensitive
        String fileExtension = getFileExtension(originalFilename).toLowerCase();

        switch (fileExtension) {
            case "pdf":
                return signPdfDocument(bytes, privateKey, signerName);
            case "doc":
            case "docx":
                return signWordDocument(bytes, privateKey, signerName,fileExtension);
            case "xlsx":
                return signExcelDocument(bytes, privateKey, signerName);
            case "pptx":
                return signPowerPointDocument(bytes, privateKey, signerName);
            default:
                throw new IllegalArgumentException("Unsupported document format: " + originalFilename);
        }
    }


    private Long getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getId) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }

    // Utility method to extract file extension
    private String getFileExtension(String filename) {
        int lastIndex = filename.lastIndexOf('.');
        return (lastIndex == -1) ? "" : filename.substring(lastIndex + 1);
    }


    public String generateDocumentHash(String filePath) throws Exception {
        System.out.println("Generating hash for file: " + filePath);

        if (!Files.exists(Paths.get(filePath))) {
            System.err.println("⚠️ ERROR: File not found at path: " + filePath);
            throw new RuntimeException("File not found at path: " + filePath);
        }

        byte[] fileBytes = Files.readAllBytes(Paths.get(filePath));

        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(fileBytes);

        return Base64.getEncoder().encodeToString(hashBytes);
    }



    private PrivateKey getPrivateKeyFromString(String key) throws Exception {
        byte[] byteKey = Base64.getDecoder().decode(key);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(byteKey);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePrivate(keySpec);
    }

    private PublicKey getPublicKeyFromString(String key) throws Exception {
        byte[] byteKey = Base64.getDecoder().decode(key);
        X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(byteKey);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(x509EncodedKeySpec);
    }



//    public boolean verifySignedDocument(byte[] originalBytes, byte[] signedBytes, PublicKey publicKey) throws Exception {
//        Signature signature = Signature.getInstance("SHA256withRSA");
//        signature.initVerify(publicKey);
//        signature.update(originalBytes);
//
//        // Verify the signature
//        return signature.verify(signedBytes);
//    }

    public boolean verifyEmbeddedPdfSignature(String signedPdfPath) throws Exception {
        try (PdfReader reader = new PdfReader(signedPdfPath)) {
            PdfDocument pdfDoc = new PdfDocument(reader);
            SignatureUtil signUtil = new SignatureUtil(pdfDoc);
            List<String> signatureNames = signUtil.getSignatureNames();

            if (signatureNames.isEmpty()) {
                System.out.println("No signature found in PDF.");
                return false;
            }

            for (String name : signatureNames) {
                PdfPKCS7 pkcs7 = signUtil.readSignatureData(name);
                boolean result = pkcs7.verifySignatureIntegrityAndAuthenticity();
                System.out.println("Signature '" + name + "' verified: " + result);
                if (!result) return false; // Fail fast on first invalid signature
            }

            return true; // All embedded signatures are valid
        }
    }


}
