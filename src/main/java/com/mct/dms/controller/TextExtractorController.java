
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
import org.springframework.beans.factory.annotation.Value;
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
    private final AuditLogService auditLogService;

    @Autowired
    public TextExtractorController(DocumentDataWithPermissionService documentService,
                                   AuditLogService auditLogService,
                                   @Value("${tesseract.datapath}") String tessDataPath,
                                   @Value("${tesseract.language}") String language) {
        this.documentService = documentService;
        this.auditLogService = auditLogService;

        this.tesseract = new Tesseract();
        this.tesseract.setDatapath(tessDataPath);
        this.tesseract.setLanguage(language);
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("documentId") Long documentId) {
        try {
            // Get file path from document ID
            String filePath = documentService.getFilePathByDocumentId(documentId);
            File file = new File(filePath);

            // Process the PDF and extract text
            String extractedText = extractTextFromPDF(file);

            // Get the logged-in user's email
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String loggedInUserEmail = authentication.getName();

            // Log the extraction action
            auditLogService.logAction("EXTRACT_TEXT", "Document", documentId, loggedInUserEmail);

            return extractedText;
        } catch (IOException | TesseractException e) {
            return "Error extracting text: " + e.getMessage();
        }
    }

    private String extractTextFromPDF(File file) throws IOException, TesseractException {
        try (PDDocument document = PDDocument.load(file)) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            StringBuilder extractedText = new StringBuilder();

            // Extract text from each page
            for (int page = 0; page < document.getNumberOfPages(); ++page) {
                BufferedImage pageImage = pdfRenderer.renderImageWithDPI(page, 300);
                String pageText = tesseract.doOCR(pageImage);
                extractedText.append(pageText).append("\n");
            }

            return extractedText.toString();
        }
    }
}
