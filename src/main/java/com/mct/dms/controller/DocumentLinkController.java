package com.mct.dms.controller;

import com.mct.dms.dto.DocumentLinkDTO;
import com.mct.dms.services.DocumentLinkService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/document-links")
public class DocumentLinkController {

    @Autowired
    private DocumentLinkService documentLinkService;

    @PostMapping("/link-docs")
    public ResponseEntity<String> linkDocuments(@RequestParam Long docId1, @RequestParam Long docId2) {
       try {
           documentLinkService.linkDocuments(docId1, docId2);
           return ResponseEntity.ok("Documents linked successfully.");
       }catch (Exception e)
       {
           log.error(" Getting error in linking document: {}", e.getMessage(), e);
           return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Getting error in linking document");
       }
    }

    @GetMapping("/{id}/linked")
    public ResponseEntity<List<DocumentLinkDTO>> getLinkedDocuments(@PathVariable Long id) {
      try {
          return ResponseEntity.ok(documentLinkService.getLinkedDocuments(id));
      } catch (Exception e) {

          log.error(" Getting error in get linked document: {}", e.getMessage(), e);
          throw new RuntimeException(e.getMessage());
      }
    }
     


     @DeleteMapping("/unlink")
    public ResponseEntity<String> unlinkDocuments(@RequestParam Long docId1, @RequestParam Long docId2) {
      try{
        documentLinkService.unlinkDocuments(docId1, docId2);
        return ResponseEntity.ok("Documents unlinked successfully.");}
      catch (Exception e)
      {
          log.error("Error in unlinking document: {}", e.getMessage());
          throw new RuntimeException(e.getMessage());
      }
    }

}
