//package com.mct.dms.controller;
//
//import com.mct.dms.services.DocumentScanningService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.io.IOException;
//import java.util.List;
//
//@RestController
//@RequestMapping("/scan")
//public class DocumentScanningController {
//
//
//    @Autowired
//    private DocumentScanningService documentScanningService;
//
//    @GetMapping("/list")
//    public ResponseEntity<List<String>> listAvailableScanners() {
//        List<String> scanners = documentScanningService.listAvailableScanners();
//        return ResponseEntity.ok(scanners);
//    }
//
//    @PostMapping("/scan")
//    public ResponseEntity<String> scanDocument(@RequestParam String scannerName, @RequestParam String documentName) {
//        try {
//            documentScanningService.scanAndSaveDocument(scannerName, documentName);
//            return ResponseEntity.ok("Document scanned and saved successfully.");
//        } catch (IOException e) {
//            return ResponseEntity.status(500).body("Failed to scan and save document: " + e.getMessage());
//        }
//    }
//}
