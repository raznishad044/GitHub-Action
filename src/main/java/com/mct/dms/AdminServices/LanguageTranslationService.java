package com.mct.dms.AdminServices;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.apache.commons.imaging.ImageReadException;
import org.apache.commons.imaging.Imaging;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFTextShape;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.repositories.DocumentRepository;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;


@Service
public class LanguageTranslationService {

    @Autowired
    private DocumentRepository documentRepository;

    @Value("${tesseract.datapath}")
    private static String tesseractDatapath;
    
        @Value("${python.scriptPath}")
        private String scriptPath;
    
        private static final Map<String, Function<byte[], String>> fileExtractors = createFileExtractors();
    
        private static final Logger log = LoggerFactory.getLogger(LanguageTranslationService.class);
    
        // Map to handle file extensions and their corresponding text extraction methods
        private static Map<String, Function<byte[], String>> createFileExtractors() {
            Map<String, Function<byte[], String>> extractors = new HashMap<>();
            extractors.put("pdf", fileData -> extractTextFromPdf(fileData));
            extractors.put("docx", fileData -> extractTextFromDocx(fileData));
            extractors.put("pptx", fileData -> extractTextFromPptx(fileData));
            extractors.put("jpg", fileData -> extractTextFromImage(fileData));
            extractors.put("jpeg", fileData -> extractTextFromImage(fileData));
            extractors.put("png", fileData -> extractTextFromImage(fileData));
            extractors.put("bmp", fileData -> extractTextFromImage(fileData));
            extractors.put("tif", fileData -> extractTextFromTiff(fileData));
            extractors.put("tiff", fileData -> extractTextFromTiff(fileData));
            return extractors;
        }
    
        // Extract text from the document based on its type (image, PDF, DOCX, PPTX, etc.)
        public String extractTextFromDocument(Long documentId) throws Exception {
            DocumentEntity documentEntity = documentRepository.findById(documentId)
                    .orElseThrow(() -> new IllegalArgumentException("Document not found for ID: " + documentId));
    
            byte[] fileData = documentEntity.getFileData();
            String fileExtension = getFileExtension(documentEntity.getFileName()).toLowerCase();
    
            Function<byte[], String> extractor = fileExtractors.get(fileExtension);
            if (extractor != null) {
                return extractor.apply(fileData);
            } else {
                throw new UnsupportedOperationException("Unsupported file type: " + fileExtension);
            }
        }
    
        // Helper method to get file extension
        private String getFileExtension(String fileName) {
            int lastDotIndex = fileName.lastIndexOf('.');
            return (lastDotIndex != -1) ? fileName.substring(lastDotIndex + 1) : "";
        }
    
        // Extract text from image (JPG, PNG, etc.) using Tesseract OCR
        private static String extractTextFromImage(byte[] fileData) {
            try {
                File tempFile = File.createTempFile("temp", ".jpg");
                Files.write(tempFile.toPath(), fileData);
    
                Tesseract tesseract = new Tesseract();
                tesseract.setDatapath(tesseractDatapath);
            return tesseract.doOCR(tempFile);
        } catch (TesseractException | IOException e) {
            throw new RuntimeException("Error extracting text from image", e);
        }
    }

     // Extract text from TIFF image file
    private static String extractTextFromTiff(byte[] fileData) {
    try {
        // Convert TIFF byte data to a buffered image
        BufferedImage bufferedImage = Imaging.getBufferedImage(new ByteArrayInputStream(fileData));

        // Configure Tesseract OCR
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath(tesseractDatapath);

        // Perform OCR on the buffered image
        return tesseract.doOCR(bufferedImage);
    } catch (ImageReadException e) {
        throw new RuntimeException("Error reading TIFF image", e);
    } catch (TesseractException | IOException e) {
        throw new RuntimeException("Error performing OCR on TIFF image", e);
    }
}

    

    // Extract text from PDF
    private static String extractTextFromPdf(byte[] fileData) {
        try (PDDocument document = PDDocument.load(fileData)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (IOException e) {
            throw new RuntimeException("Error extracting text from PDF", e);
        }
    }

    // Extract text from DOCX file
    private static String extractTextFromDocx(byte[] fileData) {
        try (XWPFDocument doc = new XWPFDocument(new ByteArrayInputStream(fileData))) {
            StringBuilder text = new StringBuilder();
            doc.getParagraphs().forEach(para -> text.append(para.getText()).append("\n"));
            return text.toString();
        } catch (IOException e) {
            throw new RuntimeException("Error extracting text from DOCX", e);
        }
    }

    // Extract text from PPTX file
    private static String extractTextFromPptx(byte[] fileData) {
        try (XMLSlideShow ppt = new XMLSlideShow(new ByteArrayInputStream(fileData))) {
            StringBuilder text = new StringBuilder();
            ppt.getSlides().forEach(slide -> slide.getShapes().forEach(shape -> {
                if (shape instanceof XSLFTextShape) {
                    XSLFTextShape textShape = (XSLFTextShape) shape;
                    textShape.getTextParagraphs().forEach(paragraph -> 
                        paragraph.getTextRuns().forEach(textRun -> 
                            text.append(textRun.getRawText()).append("\n")
                        )
                    );
                }
            }));
            return text.toString();
        } catch (IOException e) {
            throw new RuntimeException("Error extracting text from PPTX", e);
        }
    }

    // Translate the extracted text using a Python script
    public String translateText(String extractedText, String targetLanguage) throws IOException {
        ProcessBuilder processBuilder = new ProcessBuilder("python", scriptPath, extractedText, targetLanguage);
        Process process = processBuilder.start();

        String output = readProcessOutput(process.getInputStream());
        String errorOutput = readProcessOutput(process.getErrorStream());

        if (!errorOutput.isEmpty()) {
            throw new IOException("Python script error: " + errorOutput);
        }

        return output.trim(); // Return the translated text
    }

    private String readProcessOutput(InputStream inputStream) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            return output.toString();
        }
    }
}
