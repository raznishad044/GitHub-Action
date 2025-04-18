package com.mct.dms.controller;

import com.mct.dms.dto.DocumentLinkDTO;
import com.mct.dms.services.DocumentLinkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
