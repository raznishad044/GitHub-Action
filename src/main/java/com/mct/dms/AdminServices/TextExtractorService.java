package com.mct.dms.AdminServices;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mct.dms.AdminServices.config.TesseractConfig;
import com.mct.dms.repositories.DocumentRepository;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

@Service
public class TextExtractorService {

    @Value("${tesseract.datapath}")
    private String tesseractDatapath;

    private static final Logger log = LoggerFactory.getLogger(TextExtractorService.class);
    private final Tesseract tesseract;

    @Autowired
    private DocumentRepository documentRepository; // Inject repository for dynamic file paths

    public TextExtractorService(TesseractConfig config) {

        tesseract = new Tesseract();
        tesseract.setDatapath(config.getTesseractDatapath());
        tesseract.setLanguage(config.getTesseractLanguage());
    }

    // New method to extract text from a file path
    public String extractTextFromFilePath(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IllegalArgumentException("File not found at path: " + filePath);
        }

        String fileType = getFileExtension(file.getName());

        try {
            return extractText(file, fileType);
        } catch (IOException | TesseractException e) {
            log.error("Error extracting text from file {}: {}", file.getName(), e.getMessage());
            return "Error extracting text: " + e.getMessage();
        }
    }

    private String getFileExtension(String fileName) {
        String fileExtension = "";
        int i = fileName.lastIndexOf('.');
        if (i > 0) {
            fileExtension = fileName.substring(i + 1).toLowerCase();
        }
        return fileExtension;
    }

    private String extractText(File file, String fileType) throws IOException, TesseractException {
        if (fileType.equalsIgnoreCase("pdf")) {
            return extractTextFromPdf(file);
        } else if (fileType.equalsIgnoreCase("txt")) {
            return new String(java.nio.file.Files.readAllBytes(file.toPath()));
        } else if (fileType.equalsIgnoreCase("jpg") || fileType.equalsIgnoreCase("jpeg") || fileType.equalsIgnoreCase("png")) {
            return extractTextFromImage(file);
        } else {
            throw new UnsupportedOperationException("Unsupported file type: " + fileType);
        }
    }

    private String extractTextFromPdf(File file) throws IOException, TesseractException {
        try (PDDocument document = PDDocument.load(file)) {
            PDFTextStripper pdfStripper = new PDFTextStripper();
            String extractedText = pdfStripper.getText(document);
            
            if (extractedText.trim().isEmpty()) {
                log.warn("PDF contains no text, using OCR for file: {}", file.getName());
                return tesseract.doOCR(file);
            }
            
            return extractedText;
        } catch (IOException e) {
            log.error("Failed to read PDF file {}: {}", file.getName(), e.getMessage(), e);
            throw e;
        }
    }
        private String extractTextFromImage(File file) throws IOException, TesseractException {
        BufferedImage image = ImageIO.read(file);
        return tesseract.doOCR(image);
    }




    // Overloaded method that takes DocumentEntity and extracts text based on the file
//    public String extractTextFromDocument(Optional<DocumentEntity> documentOpt) {
//        DocumentEntity document = documentOpt.orElseThrow(() -> new IllegalArgumentException("Document not found"));
//
//        // String filePath = document.getFilePath();
//        // File file = new File(filePath);
//        byte[] fileData = document.getFileData();
//
//        if (fileData == null || fileData.length == 0) {
//
//            throw new IllegalArgumentException("No file Data found for id :" + document.getId());
//        }
//
//        // Extract file type based on file name or mime type
//        String fileName = document.getFileName();
//        String fileType = getFileExtension(fileName);  // Extract the file extension
//
//        try {
//            return extractText(fileData, fileType);  // Pass the correct file type to extractText
//        } catch (IOException | TesseractException e) {
//            log.error("Error extracting text from document ID {}: {}", document.getId(), e.getMessage());
//            return "Error extracting text: " + e.getMessage();
//        }
//    }
//
//
//
//    private String getFileExtension(String fileName) {
//        String fileExtension = "";
//        int i = fileName.lastIndexOf('.');
//        if (i > 0) {
//            fileExtension = fileName.substring(i + 1).toLowerCase();
//        }
//        return fileExtension;
//    }
//
//    private String extractText(byte[] fileData, String fileType) throws IOException, TesseractException {
//        // Create a temporary file to process the data
//        File tempFile = File.createTempFile("tempFile", "." + fileType);
//
//        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
//            fos.write(fileData);
//        }
//
//        if (fileType.equalsIgnoreCase("pdf")) {
//            return extractTextFromPdf(tempFile);
//        } else if (fileType.equalsIgnoreCase("txt")) {
//            return new String(java.nio.file.Files.readAllBytes(tempFile.toPath()));
//        } else if (fileType.equalsIgnoreCase("jpg") || fileType.equalsIgnoreCase("jpeg") || fileType.equalsIgnoreCase("png")) {
//            return extractTextFromImage(tempFile);
//        } else {
//            throw new UnsupportedOperationException("Unsupported file type: " + fileType);
//        }
//    }
//
//    private String extractTextFromPdf(File file) throws IOException, TesseractException {
//        PDDocument document = PDDocument.load(file);
//        PDFTextStripper pdfStripper = new PDFTextStripper();
//        String extractedText = pdfStripper.getText(document);
//        document.close();
//
//        if (extractedText.trim().isEmpty()) {
//            log.debug("Fallback to OCR for file: {}", file.getName());
//            return tesseract.doOCR(file);
//        }
//
//        return extractedText;
//    }
//
//    private String extractTextFromImage(File file) throws IOException, TesseractException {
//        BufferedImage image = ImageIO.read(file);
//        return tesseract.doOCR(image);
//    }
//     private static final Logger log = LoggerFactory.getLogger(TextExtractorService.class);

//     private final Tesseract tesseract;
//     public TextExtractorService(TesseractConfig config) {
//         tesseract = new Tesseract();
//         tesseract.setDatapath(config.getTesseractDatapath());
//         tesseract.setLanguage(config.getTesseractLanguage());
//     }
//     public String extractText(MultipartFile file) {
//         String fileName = file.getOriginalFilename();
//         if (fileName == null) {
//             throw new IllegalArgumentException("File name cannot be null");
//         }
//         try {
//             if (fileName.endsWith(".pdf")) {
//                 return extractTextFromPdf(file);
// //            } else if (fileName.endsWith(".doc") || fileName.endsWith(".docx")) {
// //                return extractTextFromWord(file);
//             } else if (fileName.endsWith(".txt")) {
//                 return new String(file.getBytes());
//             } else if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") || fileName.endsWith(".png")) {
//                 return extractTextFromImage(file);
//             } else if (fileName.endsWith(".xls") || fileName.endsWith(".xlsx")) {
//                 return extractTextFromExcel(file);
//             } else {
//                 throw new UnsupportedOperationException("Unsupported file type: " + fileName);
//             }
//         } catch (IOException | TesseractException e) {
//             e.printStackTrace();
//             return "Error extracting text: " + e.getMessage();
//         }
//     }
//     private String extractTextFromPdf(MultipartFile file) throws IOException, TesseractException {
//         File tempFile = File.createTempFile("tempPdf", ".pdf");
//         file.transferTo(tempFile);
//         PDDocument document = PDDocument.load(tempFile);
//         PDFTextStripper pdfStripper = new PDFTextStripper();
//         String extractedText = pdfStripper.getText(document);
//         document.close();
//         // Fallback to OCR if no text is found
//         if (extractedText.trim().isEmpty()) {
//             return tesseract.doOCR(tempFile);
//         }
//         return extractedText;
//     }
//     private String extractTextFromImage(MultipartFile file) throws IOException, TesseractException {
//         File tempFile = File.createTempFile("tempImage", ".jpg"); // Assuming JPEG format, modify as needed
//         file.transferTo(tempFile);
//         BufferedImage image = ImageIO.read(tempFile);
//         return tesseract.doOCR(image);
//     }
//     private String extractTextFromExcel(MultipartFile file) throws IOException {
//         StringBuilder extractedText = new StringBuilder();
//         InputStream inputStream = file.getInputStream();
//         Workbook workbook = new XSSFWorkbook(inputStream);
//         for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
//             Sheet sheet = workbook.getSheetAt(i);
//             Iterator<Row> rowIterator = sheet.iterator();
//             while (rowIterator.hasNext()) {
//                 Row row = rowIterator.next();
//                 Iterator<Cell> cellIterator = row.cellIterator();
//                 while (cellIterator.hasNext()) {
//                     Cell cell = cellIterator.next();
//                     extractedText.append(cell.toString()).append(" ");
//                 }
//                 extractedText.append("\n");
//             }
//         }
//         workbook.close();
//         return extractedText.toString();
//     }
}