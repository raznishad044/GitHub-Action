package com.mct.dms.controller;

import com.mct.dms.services.EnhancedMetadataService;
import com.mct.dms.services.MetadataSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/metaSearch")
public class MetadataSearchController {

    @Autowired
    private MetadataSearchService metadataSearchService;

    /**
     * Search documents and folders by metadata.
     * @param searchCriteria List of metadata search criteria
     * @return List of matching documents and folders
     */
    @PostMapping("/docsAndFolder")
    public ResponseEntity<List<Object>> searchByMetadata(@RequestBody List<MetadataSearchService.MetadataSearchCriteria> searchCriteria) {
        List<Object> results = metadataSearchService.searchByMetadata(searchCriteria);
        return ResponseEntity.ok(results);
    }

    /**
     * Update a metadata value.
     * @param metadataId Metadata ID to update
     * @param newValue New value for metadata
     * @return Response message
     */
    @PutMapping("/update/{metadataId}")
    public ResponseEntity<String> updateMetadata(@PathVariable Long metadataId, @RequestParam String newValue) {
        metadataSearchService.updateMetadata(metadataId, newValue);
        return ResponseEntity.ok("Metadata updated successfully");
    }

    /**
     * Delete a metadata entry.
     * @param metadataId Metadata ID to delete
     * @return Response message
     */
    @DeleteMapping("/delete/{metadataId}")
    public ResponseEntity<String> deleteMetadata(@PathVariable Long metadataId) {
        metadataSearchService.deleteMetadata(metadataId);
        return ResponseEntity.ok("Metadata deleted successfully");
    }
}
