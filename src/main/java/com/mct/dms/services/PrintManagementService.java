package com.mct.dms.services;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.repositories.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.bluetooth.*;
import javax.print.*;
import javax.print.attribute.HashPrintRequestAttributeSet;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class PrintManagementService {

    @Autowired
    private DocumentRepository documentRepository;

    @Value("${dms.base-folder-path}")
    private String baseFolderPath;


public ResponseEntity<?> printDocument(Long documentId) {
    try {
        // Fetch the document from the database
        DocumentEntity documentEntity = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

        // Use the filePath from the document entity
        String filePath = documentEntity.getFilePath();
        if (filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException("File path is not set for document ID: " + documentId);
        }

        // Send the document to printer
        sendPdfToPrinter(filePath);

        return ResponseEntity.ok("Document printed successfully!");
    } catch (Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error printing document: " + e.getMessage());
    }
}

    private String generatePdf(DocumentEntity documentEntity) throws DocumentException, IOException {
        String pdfFilePath = baseFolderPath + File.separator + documentEntity.getFileName() + ".pdf";
        Document pdfDocument = new Document();
        PdfWriter.getInstance(pdfDocument, new FileOutputStream(pdfFilePath));
        pdfDocument.open();
        pdfDocument.add(new Paragraph("Document ID: " + documentEntity.getId()));
        pdfDocument.add(new Paragraph("File Name: " + documentEntity.getFileName()));
        pdfDocument.add(new Paragraph("Description: " + documentEntity.getDescription()));
        pdfDocument.close();
        return pdfFilePath;
    }

    private void sendPdfToPrinter(String pdfFilePath) throws PrintException, IOException {
        FileInputStream fis = new FileInputStream(pdfFilePath);
        Doc pdfDoc = new SimpleDoc(fis, DocFlavor.INPUT_STREAM.AUTOSENSE, null);
        PrintService printService = PrintServiceLookup.lookupDefaultPrintService();

        if (printService != null) {
            DocPrintJob printJob = printService.createPrintJob();
            printJob.print(pdfDoc, new HashPrintRequestAttributeSet());
        } else {
            throw new PrintException("No printer found");
        }
        fis.close();
    }

//    private void sendPdfToPrinter(String pdfFilePath) throws PrintException, IOException {
//        FileInputStream fis = new FileInputStream(pdfFilePath);
//        Doc pdfDoc = new SimpleDoc(fis, DocFlavor.INPUT_STREAM.AUTOSENSE, null);
//
//        // Find a specific printer by name
//        PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
//        PrintService selectedService = null;
//        for (PrintService service : printServices) {
//            if (service.getName().equals("hpbd280a (HP DeskJet 4670 series")) {
//                selectedService = service;
//                break;
//            }
//        }

//        if (selectedService != null) {
//            DocPrintJob printJob = selectedService.createPrintJob();
//            printJob.print(pdfDoc, new HashPrintRequestAttributeSet());
//        } else {
//            throw new PrintException("Specified printer not found");
//        }
//        fis.close();
//    }
    private void listAvailablePrinters() {
        PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
        System.out.println("Available printers:");
        for (PrintService service : printServices) {
            System.out.println(service.getName());
        }
    }


    public ResponseEntity<?> getDocumentDetails(Long documentId) {
        try {
            DocumentEntity documentEntity = documentRepository.findById(documentId)
                    .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));
            return ResponseEntity.ok(documentEntity);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching document: " + e.getMessage());
        }
    }

    public ResponseEntity<?> listAvailableDevices() {
        try {
            // List printers
            List<String> printerNames = listPrinters();

            // Placeholder for listing Bluetooth devices
            List<String> bluetoothDevices = listBluetoothDevices();

            // Placeholder for listing multimedia devices
            List<String> multimediaDevices = listMultimediaDevices();

            // Combine all device lists
            List<String> allDevices = Stream.of(printerNames, bluetoothDevices, multimediaDevices)
                    .flatMap(List::stream)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(allDevices);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error listing devices: " + e.getMessage());
        }
    }

    private List<String> listPrinters() {
        PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
        return Stream.of(printServices)
                .map(PrintService::getName)
                .collect(Collectors.toList());
    }

    private List<String> listBluetoothDevices() {
        // Implement Bluetooth device listing logic here
        // This is a placeholder implementation
        return List.of("Bluetooth Device 1", "Bluetooth Device 2");
    }

    private List<String> listMultimediaDevices() {
        // Implement multimedia device listing logic here
        // This is a placeholder implementation
        return List.of("Multimedia Device 1", "Multimedia Device 2");
    }


    public ResponseEntity<?> printDocumentToSelectedPrinter(Long documentId, String printerName) {
        try {
            DocumentEntity documentEntity = documentRepository.findById(documentId)
                    .orElseThrow(() -> new IllegalArgumentException("Document not found with ID: " + documentId));

            String filePath = documentEntity.getFilePath();
            if (filePath == null || filePath.isEmpty()) {
                throw new IllegalArgumentException("File path is not set for document ID: " + documentId);
            }

            sendPdfToPrinter(filePath, printerName);
            return ResponseEntity.ok("Document printed successfully on printer: " + printerName);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error printing document: " + e.getMessage());
        }
    }

    private void sendPdfToPrinter(String pdfFilePath, String printerName) throws PrintException, IOException {
        FileInputStream fis = new FileInputStream(pdfFilePath);
        Doc pdfDoc = new SimpleDoc(fis, DocFlavor.INPUT_STREAM.AUTOSENSE, null);

        PrintService[] printServices = PrintServiceLookup.lookupPrintServices(null, null);
        PrintService selectedService = null;
        for (PrintService service : printServices) {
            if (service.getName().equals(printerName)) {
                selectedService = service;
                break;
            }
        }

        if (selectedService != null) {
            DocPrintJob printJob = selectedService.createPrintJob();
            printJob.print(pdfDoc, new HashPrintRequestAttributeSet());
        } else {
            throw new PrintException("Specified printer not found");
        }
        fis.close();
    }
}

