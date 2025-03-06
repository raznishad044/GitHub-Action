
package com.mct.dms.controller;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import com.mct.dms.repositories.DocumentRepository;
import com.mct.dms.services.AuditLogService;
import com.mct.dms.services.DocumentDataWithPermissionService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

@RestController
@RequestMapping("/tesseract")
public class TextExtractorController {

    private final ITesseract tesseract;
    private final DocumentDataWithPermissionService documentService;


    @Autowired
    public TextExtractorController(DocumentDataWithPermissionService documentService) {
        this.documentService = documentService;
        tesseract = new Tesseract();
        tesseract.setDatapath("/usr/share/tesseract-ocr/4.00/tessdata"); // Path to tessdata directory
        tesseract.setLanguage("hin+eng");
      //  tesseract.setLanguage("asm+ben+bod+dog+guj+hin+eng+kan+kas+kok+mai+mal+mni+mar+nep+ori+pan+san+sat+snd+tam+kha+lus+tel+urd");
    }

    @Autowired
    private AuditLogService auditLogService;



    @PostMapping("/upload")
    public String uploadFile(@RequestParam("documentId") Long documentId) {
        try {
            String filePath = documentService.getFilePathByDocumentId(documentId);
            File file = new File(filePath);

            if (!isSupportedFileFormat(file)) {
                return "Error: Unsupported file format. Only PDF files are supported.";
            }
            // Log file path retrieval
            logFilePathRetrieval(documentId, filePath);

            try (PDDocument document = PDDocument.load(file)) {
                PDFRenderer pdfRenderer = new PDFRenderer(document);
                StringBuilder extractedText = new StringBuilder();

                // Extract text from each page of the PDF
                for (int page = 0; page < document.getNumberOfPages(); ++page) {
                    BufferedImage pageImage = pdfRenderer.renderImageWithDPI(page, 300);
                    String pageText = tesseract.doOCR(pageImage);
                    extractedText.append(pageText).append("\n");
                }

                // Retrieve the logged-in user's email
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                String loggedInUserEmail = authentication.getName();

                // Log the text extraction action
                auditLogService.logAction("EXTRACT_TEXT", "Document", documentId, loggedInUserEmail);

                return extractedText.toString(); // Return combined extracted text
            }
        } catch (TesseractException | IOException e) {
            // Log the error
            logError(documentId, e.getMessage());
            return "Error: " + e.getMessage();
        }
    }

    private void logFilePathRetrieval(Long documentId, String filePath) {
        String loggedInUserEmail = getLoggedInUserEmail();
        auditLogService.logAction("RETRIEVE_FILE_PATH", "Document", documentId, loggedInUserEmail);
        System.out.println("File path retrieved for document ID " + documentId + ": " + filePath);
    }

    private void logError(Long documentId, String errorMessage) {
        String loggedInUserEmail = getLoggedInUserEmail();
        auditLogService.logAction("ERROR", "Document", documentId, loggedInUserEmail);
        System.err.println("Error for document ID " + documentId + ": " + errorMessage);
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : "Anonymous";
    }

    private boolean isSupportedFileFormat(File file) {
        String fileName = file.getName().toLowerCase();
        return fileName.endsWith(".pdf") || fileName.endsWith(".txt") || fileName.endsWith(".jpeg");
    }

}
