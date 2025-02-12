package com.mct.dms.controller;


import com.mct.dms.dto.*;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.MetadataGroup;
import com.mct.dms.entities.MetadataValue;
import com.mct.dms.repositories.MetadataGroupRepo;
import com.mct.dms.services.MetadaCreateService;
import com.mct.dms.services.MetadataSearchService;
import com.mct.dms.services.MetadataService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/metadata")
public class MetadataController {

    @Autowired
    private MetadataService metadataService;


    @Autowired
    private MetadataSearchService metadataSearchService;

    @Autowired
    private MetadaCreateService metadaCreateService;

    @Autowired
    private MetadataGroupRepo metadataGroupRepo;


    @PostMapping("/create-group")
    public ResponseEntity<MetadataGroup2DTO> createMetadataGroup(@RequestBody MetadataGroup2DTO requestDTO) {
        MetadataGroup2DTO createdGroup = metadaCreateService.createMetadataGroup(requestDTO);
        return ResponseEntity.ok(createdGroup);
    }

//    @PostMapping("/assign/{documentId}")
//    public ResponseEntity<Void> addMetadataToDocument(@PathVariable Long documentId, @RequestBody MetadataAssignmentDTO requestDTO) {
//        metadataService.addMetadataToDocument(documentId, requestDTO);
//        return ResponseEntity.ok().build();
//    }

//    @GetMapping("/search")
//    public ResponseEntity<List<DocumentEntity>> searchDocumentsByMetadata(@RequestBody MetadataSearchDTO searchDTO) {
//        List<DocumentEntity> documents = metadataService.searchDocumentsByMetadata(searchDTO);
//        return ResponseEntity.ok(documents);
//    }

//    @PutMapping("/update/{documentId}")
//    public ResponseEntity<Void> updateDocumentMetadata(@PathVariable Long documentId, @RequestBody MetadataAssignmentDTO updatedMetadata) {
//        metadataService.updateDocumentMetadata(documentId, updatedMetadata);
//        return ResponseEntity.ok().build();
//    }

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
     * Update metadata for a specific document.
     * @param documentId Document ID
     * @param metadataId Metadata ID to update
     * @param newValue New value for metadata
     * @return Response message
     */
    @PutMapping("/update/document/{documentId}/{metadataId}")
    public ResponseEntity<String> updateMetadataForDocument(@PathVariable Long documentId, @PathVariable Long metadataId, @RequestParam String newValue) {
        metadataSearchService.updateMetadataForDocument(documentId, metadataId, newValue);
        return ResponseEntity.ok("Metadata for document updated successfully");
    }


    @PutMapping("/metaGroups/{groupId}")
    public ResponseEntity<?> deleteMetadataGroup(@PathVariable Long groupId) {
        try {
            metadataService.deleteMetadataGroup(groupId);
            return ResponseEntity.ok(Map.of("success", true, "message", "Metadata group deleted successfully"));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false, "message", e.getMessage()));
        } catch (DataIntegrityViolationException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "success", false,
                    "message", "Cannot delete group: It has associated metadata values that must be removed first."
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "An unexpected error occurred: " + e.getMessage()
            ));
        }
    }


    @GetMapping("/all")
    public ResponseEntity<List<MetadataGroupStructuredDTO>> getAllGroupNames() {
        return ResponseEntity.ok(metadataService.getAllStructuredMetadataGroups());
    }


    /**
     * Get all metadata entries.
     * @return List of all metadata
     */
    @GetMapping("/groups")
    public ResponseEntity<List<MetadataValue>> getAllMetadata() {
        List<MetadataValue> metadataList = metadataSearchService.getAllMetadata();
        return ResponseEntity.ok(metadataList);
    }

    }

