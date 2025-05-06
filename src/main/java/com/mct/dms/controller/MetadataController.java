package com.mct.dms.controller;


import com.mct.dms.dto.MetadataGroup2DTO;
import com.mct.dms.dto.MetadataGroupStructuredDTO;
import com.mct.dms.entities.MetadataValue;
import com.mct.dms.repositories.MetadataGroupRepo;
import com.mct.dms.services.MetadaCreateService;
import com.mct.dms.services.MetadataSearchService;
import com.mct.dms.services.MetadataService;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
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
        try {
            MetadataGroup2DTO createdGroup = metadaCreateService.createMetadataGroup(requestDTO);
            return ResponseEntity.ok(createdGroup);
        } catch (Exception e) {
            log.error("Error creating metadata group: {}", e.getMessage(), e);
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

    @PutMapping("/update/document/{documentId}/{metadataId}")
     public ResponseEntity<String> updateMetadataForDocument(@PathVariable Long documentId, @PathVariable Long metadataId, @RequestParam String newValue) {
        try {
            metadataSearchService.updateMetadataForDocument(documentId, metadataId, newValue);
            return ResponseEntity.ok("Metadata for document updated successfully");
        } catch (Exception e) {
            log.error("Error updating metadata for document: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating metadata for document");
        }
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
        try {
            return ResponseEntity.ok(metadataService.getAllStructuredMetadataGroups());
        } catch (Exception e) {
            log.error("Error fetching all metadata group names: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }



    @GetMapping("/groups")
    public ResponseEntity<List<MetadataValue>> getAllMetadata() {
        try {
            List<MetadataValue> metadataList = metadataSearchService.getAllMetadata();
            return ResponseEntity.ok(metadataList);
        } catch (Exception e) {
            log.error("Error fetching all metadata: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    }

