package com.mct.dms.AdminServices;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.AdminServices.config.TesseractConfig;

import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

@Service
public class TextExtractorService {

    private static final Logger log = LoggerFactory.getLogger(TextExtractorService.class);

    private final Tesseract tesseract;

    public TextExtractorService(TesseractConfig config) {
        tesseract = new Tesseract();
        tesseract.setDatapath(config.getTesseractDatapath());
        tesseract.setLanguage(config.getTesseractLanguage());
    }

    public String extractText(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new IllegalArgumentException("File name cannot be null");
        }

        try {
            if (fileName.endsWith(".pdf")) {
                return extractTextFromPdf(file);
//            } else if (fileName.endsWith(".doc") || fileName.endsWith(".docx")) {
//                return extractTextFromWord(file);
            } else if (fileName.endsWith(".txt")) {
                return new String(file.getBytes());
            } else if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") || fileName.endsWith(".png")) {
                return extractTextFromImage(file);
            } else if (fileName.endsWith(".xls") || fileName.endsWith(".xlsx")) {
                return extractTextFromExcel(file);
            } else {
                throw new UnsupportedOperationException("Unsupported file type: " + fileName);
            }
        } catch (IOException | TesseractException e) {
            e.printStackTrace();
            return "Error extracting text: " + e.getMessage();
        }
    }

    private String extractTextFromPdf(MultipartFile file) throws IOException, TesseractException {
        File tempFile = File.createTempFile("tempPdf", ".pdf");
        file.transferTo(tempFile);

        PDDocument document = PDDocument.load(tempFile);
        PDFTextStripper pdfStripper = new PDFTextStripper();
        String extractedText = pdfStripper.getText(document);
        document.close();

        // Fallback to OCR if no text is found
        if (extractedText.trim().isEmpty()) {
            return tesseract.doOCR(tempFile);
        }

        return extractedText;
    }

//    private String extractTextFromWord(MultipartFile file) throws IOException {
//        String fileName = file.getOriginalFilename();
//
//        if (fileName != null && fileName.endsWith(".doc")) {
//            InputStream inputStream = file.getInputStream();
//            HWPFDocument document = new HWPFDocument(inputStream);
//            WordExtractor extractor = new WordExtractor(document);
//            return extractor.getText();
//        } else if (fileName != null && fileName.endsWith(".docx")) {
//            InputStream inputStream = file.getInputStream();
//            XWPFDocument document = new XWPFDocument(inputStream);
//            XWPFWordExtractor extractor = new XWPFWordExtractor(document);
//            return extractor.getText();
//        }
//
//        return "";
//    }

    private String extractTextFromImage(MultipartFile file) throws IOException, TesseractException {
        File tempFile = File.createTempFile("tempImage", ".jpg"); // Assuming JPEG format, modify as needed
        file.transferTo(tempFile);

        BufferedImage image = ImageIO.read(tempFile);
        return tesseract.doOCR(image);
    }

    private String extractTextFromExcel(MultipartFile file) throws IOException {
        StringBuilder extractedText = new StringBuilder();
        InputStream inputStream = file.getInputStream();
        Workbook workbook = new XSSFWorkbook(inputStream);
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            Sheet sheet = workbook.getSheetAt(i);
            Iterator<Row> rowIterator = sheet.iterator();
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                Iterator<Cell> cellIterator = row.cellIterator();
                while (cellIterator.hasNext()) {
                    Cell cell = cellIterator.next();
                    extractedText.append(cell.toString()).append(" ");
                }
                extractedText.append("\n");
            }
        }

        workbook.close();
        return extractedText.toString();
    }
}
