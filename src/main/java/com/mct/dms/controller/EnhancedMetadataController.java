package com.mct.dms.controller;

import com.mct.dms.dto.EnhancedMetadataAssignmentDTO;
import com.mct.dms.repositories.MetadataGroupRepo;
import com.mct.dms.repositories.MetadataLabelRepo;
import com.mct.dms.services.EnhancedMetadataService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/EnhancedMetadata")
public class EnhancedMetadataController {

    private static final Logger logger = LoggerFactory.getLogger(EnhancedMetadataController.class);

    @Autowired
    private EnhancedMetadataService enhancedMetadataService;

    @Autowired
    private MetadataGroupRepo metadataGroupRepo;

    @Autowired
    private MetadataLabelRepo metadataLabelRepo;

    /**
     * Assigns metadata to documents based on various selection criteria
     * @param request The metadata assignment request containing group, document selection criteria, and metadata values
     * @return ResponseEntity with success/failure message
     */

    @PostMapping("/assign")
    public ResponseEntity<?> assignMetadata(@Valid @RequestBody EnhancedMetadataAssignmentDTO request) {
        try {
            enhancedMetadataService.assignMetadata(request);
            return ResponseEntity.ok("Metadata assigned successfully.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
