package com.mct.dms.services;

import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.print.PrintException;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.attribute.HashPrintRequestAttributeSet;

import com.mct.dms.entities.User;
import com.mct.dms.repositories.UserRepository;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.printing.PDFPageable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.repositories.DocumentRepository;

@Service
public class PrintManagementService {

    @Autowired
    private DocumentRepository documentRepository;

    @Value("${files.storage}")
    private String baseFolderPath;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private UserRepository userRepository;

    public ResponseEntity<?> printDocumentToSelectedPrinter(Long documentId, String printerName) {
        long startTime = System.currentTimeMillis();
        try {
            DocumentEntity documentEntity = documentRepository.findById(documentId)
                    .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

            String filePath = documentEntity.getFilePath();
            if (filePath == null || filePath.isEmpty()) {
                throw new IllegalArgumentException("File path is not set for document ID: " + documentId);
            }

            String fileExtension = getFileExtension(filePath);
            switch (fileExtension) {
                case "pdf":
                    sendPdfToPrinter(new FileInputStream(filePath), printerName);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported file format: " + fileExtension);
            }

            long endTime = System.currentTimeMillis();
            System.out.println("Document printed successfully on printer: " + printerName + " in " + (endTime - startTime) + " ms");
            auditLogService.logAction("Document printed successfully", "Document", documentId, getLoggedInUserEmail());
            return ResponseEntity.ok("Document printed successfully on printer: " + printerName);
        } catch (Exception e) {
            auditLogService.logAction("Error printing document", "Document", documentId, getLoggedInUserEmail());

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error printing document: " + e.getMessage());
        }
    }

    public List<String> listAvailablePrinters() {
        PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
        return Stream.of(printServices)
                .map(PrintService::getName)
                .collect(Collectors.toList());
    }


    private void sendPdfToPrinter(InputStream pdfInputStream, String printerName) throws PrintException, IOException, PrinterException {
        PDDocument document = PDDocument.load(pdfInputStream);

        PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
        PrintService selectedService = null;
        for (PrintService service : printServices) {
            if (service.getName().equals(printerName)) {
                selectedService = service;
                break;
            }
        }

        if (selectedService != null) {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setPageable(new PDFPageable(document));
            job.setPrintService(selectedService);

            try {
                job.print(new HashPrintRequestAttributeSet());
                System.out.println("Print job sent to printer: " + printerName);
            } catch (Exception e) {
                System.err.println("Error during printing: " + e.getMessage());
                throw new PrintException("Error during printing: " + e.getMessage());
            }
        } else {
            System.err.println("Specified printer not found: " + printerName);
            throw new PrintException("Specified printer not found");
        }

        document.close();
    }

    private String getFileExtension(String filePath) {
        return filePath.substring(filePath.lastIndexOf(".") + 1).toLowerCase();
    }

    private String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
    }
}

