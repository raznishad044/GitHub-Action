package com.mct.dms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.services.PrintManagementService;

@RestController
@RequestMapping("/print")
public class PrintManagementController {

    @Autowired
    private PrintManagementService printManagementService;

//    @GetMapping("/document/{documentId}")
//    public ResponseEntity<?> getDocumentDetails(@PathVariable Long documentId) {
//        return printManagementService.getDocumentDetails(documentId);
//    }

//    @GetMapping("/document/{documentId}")
//    public ResponseEntity<?> getDocumentDetails(@PathVariable Long documentId) {
//        return printManagementService.getDocumentDetails(documentId);
//    }

    @GetMapping("/bluetooth-printers")
    public ResponseEntity<?> listBluetoothPrinters() {
        try {
            return ResponseEntity.ok(printManagementService.listAvailablePrinters());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error listing Bluetooth printers: " + e.getMessage());
        }
    }


    @PostMapping("/print/{documentId}")
    public ResponseEntity<?> printDocumentToSelectedPrinter(@PathVariable Long documentId, @RequestParam String printerName) {
        return printManagementService.printDocumentToSelectedPrinter(documentId, printerName);
    }

//    @PostMapping("/document/{documentId}")
//    public ResponseEntity<?> printDocument(@PathVariable Long documentId) {
//        return printManagementService.printDocument(documentId);
//    }
}
