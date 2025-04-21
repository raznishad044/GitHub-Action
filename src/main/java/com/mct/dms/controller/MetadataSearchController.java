package com.mct.dms.controller;

import com.mct.dms.services.MetadataSearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/metaSearch")
public class MetadataSearchController {

    @Autowired
    private MetadataSearchService metadataSearchService;


    @PostMapping("/docsAndFolder")
    public ResponseEntity<List<Object>> searchByMetadata(@RequestBody List<MetadataSearchService.MetadataSearchCriteria> searchCriteria) {
        try {
            List<Object> results = metadataSearchService.searchByMetadata(searchCriteria);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            log.error("Error searching by metadata: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }



    @PutMapping("/update/{metadataId}")
    public ResponseEntity<String> updateMetadata(@PathVariable Long metadataId, @RequestParam String newValue) {
        try {
            metadataSearchService.updateMetadata(metadataId, newValue);
            return ResponseEntity.ok("Metadata updated successfully");
        } catch (Exception e) {
            log.error("Error updating metadata: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating metadata");
        }
    }


    @DeleteMapping("/delete/{metadataId}")
    public ResponseEntity<String> deleteMetadata(@PathVariable Long metadataId) {
        try {
            metadataSearchService.deleteMetadata(metadataId);
            return ResponseEntity.ok("Metadata deleted successfully");
        } catch (Exception e) {
            log.error("Error deleting metadata: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting metadata");
        }
    }
}
