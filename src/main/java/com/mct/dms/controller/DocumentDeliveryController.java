package com.mct.dms.controller;

import com.mct.dms.services.DocumentDeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/delivery")
public class DocumentDeliveryController {


    @Autowired
    private DocumentDeliveryService documentDeliveryService;


    @PostMapping("/send")
    public ResponseEntity<String> sendDocument(
            @RequestParam List<Long> documentIds,
            @RequestParam List<String> recipientEmails,
            @RequestParam String subject,
            @RequestParam String message,
            @RequestParam String senderName,
            @RequestParam String companyName) {


        try {
            documentDeliveryService.sendDocuments(documentIds, recipientEmails, subject, message, senderName, companyName);
            return ResponseEntity.ok("Document sent successfully to all receipients");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error sending document: " + e.getMessage());
        }
    }
    }

