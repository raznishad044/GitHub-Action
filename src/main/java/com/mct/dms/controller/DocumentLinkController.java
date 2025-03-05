package com.mct.dms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.dto.DocumentLinkDTO;
import com.mct.dms.services.DocumentLinkService;

@RestController
@RequestMapping("/document-links")
public class DocumentLinkController {

    @Autowired
    private DocumentLinkService documentLinkService;

    @PostMapping("/link-docs")
    public ResponseEntity<String> linkDocuments(@RequestParam Long docId1, @RequestParam Long docId2) {
        documentLinkService.linkDocuments(docId1, docId2);
        return ResponseEntity.ok("Documents linked successfully.");
    }

    // ✅ Linked Documents ko fetch karna (DTO format me)
    @GetMapping("/{id}/linked")
    public ResponseEntity<List<DocumentLinkDTO>> getLinkedDocuments(@PathVariable Long id) {
        return ResponseEntity.ok(documentLinkService.getLinkedDocuments(id));
    }
     

    // ✅ Documents unlink karna
    @DeleteMapping("/unlink")
    public ResponseEntity<String> unlinkDocuments(@RequestParam Long docId1, @RequestParam Long docId2) {
        documentLinkService.unlinkDocuments(docId1, docId2);
        return ResponseEntity.ok("Documents unlinked successfully.");
    }

}
