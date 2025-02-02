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
    private EnhancedMetadataService metadataService;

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
            metadataService.assignMetadata(request);
            return ResponseEntity.ok("Metadata assigned successfully.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    /**
     * Validates metadata assignment request structure
     * @param request The metadata assignment request to validate
     * @return ResponseEntity with validation result
     */
//    @PostMapping("/validate")
//    public ResponseEntity<?> validateAssignment(@RequestBody EnhancedMetadataAssignmentDTO request) {
//        try {
//            logger.info("Validating metadata assignment request");
//            metadataService.validateRequest(request);
//            return ResponseEntity.ok(new ApiResponse(true, "Request validation successful"));
//        } catch (IllegalArgumentException e) {
//            logger.warn("Validation failed: {}", e.getMessage());
//            return ResponseEntity
//                    .badRequest()
//                    .body(new ApiResponse(false, e.getMessage()));
//        }
//    }

//    @PostMapping("/validate")
//    public ResponseEntity<MetadataValidationDTO> validateMetadataAssignment(
//            @RequestBody EnhancedMetadataAssignmentDTO request) {
//        List<String> validationErrors = new ArrayList<>();
//
//        // 1. Validate group identification
//        validateGroupIdentification(request, validationErrors);
//
//        // 2. Validate document selection criteria
//        validateDocumentSelectionCriteria(request, validationErrors);
//
//        // 3. Validate metadata selections
//        validateMetadataSelections(request, validationErrors);
//
//        // 4. Validate group existence and labels
//        if (validationErrors.isEmpty()) {
//            validateGroupAndLabels(request, validationErrors);
//        }
//
//        MetadataValidationDTO response = new MetadataValidationDTO();
//        response.setValid(validationErrors.isEmpty());
//        response.setErrors(validationErrors);
//
//        return ResponseEntity.ok(response);
//    }
//
//    private void validateGroupIdentification(EnhancedMetadataAssignmentDTO request, List<String> errors) {
//        if (request.getMetadataGroupId() == null &&
//                (request.getMetadataGroupName() == null || request.getMetadataGroupName().trim().isEmpty())) {
//            errors.add("Either metadataGroupId or metadataGroupName must be provided");
//        }
//    }
//
//    private void validateDocumentSelectionCriteria(EnhancedMetadataAssignmentDTO request, List<String> errors) {
//        boolean hasValidSelection = !isEmpty(request.getDocumentIds()) ||
//                !isEmpty(request.getDocumentNames()) ||
//                !isEmpty(request.getFolderIds()) ||
//                !isEmpty(request.getFolderPaths());
//
//        if (!hasValidSelection) {
//            errors.add("At least one document selection criteria must be provided");
//        }
//    }
//
//    private void validateMetadataSelections(EnhancedMetadataAssignmentDTO request, List<String> errors) {
//        if (isEmpty(request.getSelections())) {
//            errors.add("Metadata selections cannot be empty");
//            return;
//        }
//
//        request.getSelections().forEach(selection -> {
//            if (selection.getLabelName() == null || selection.getLabelName().trim().isEmpty()) {
//                errors.add("Label name cannot be empty");
//            }
//            if (isEmpty(selection.getValues())) {
//                errors.add("Values for label '" + selection.getLabelName() + "' cannot be empty");
//            }
//        });
//    }
//
//    private void validateGroupAndLabels(EnhancedMetadataAssignmentDTO request, List<String> errors) {
//        MetadataGroup group;
//        try {
//            if (request.getMetadataGroupId() != null) {
//                group = metadataGroupRepo.findById(request.getMetadataGroupId())
//                        .orElse(null);
//                if (group == null) {
//                    errors.add("Metadata group not found with ID: " + request.getMetadataGroupId());
//                    return;
//                }
//            } else {
//                group = metadataGroupRepo.findByGroupName(request.getMetadataGroupName())
//                        .orElse(null);
//                if (group == null) {
//                    errors.add("Metadata group not found with name: " + request.getMetadataGroupName());
//                    return;
//                }
//            }
//
//            // Validate all labels exist in the group
//            request.getSelections().forEach(selection -> {
//                boolean labelExists = metadataLabelRepo.findByGroupAndLabelName(group, selection.getLabelName()).isPresent();
//                if (!labelExists) {
//                    errors.add("Label '" + selection.getLabelName() + "' not found in group");
//                }
//            });
//        } catch (Exception e) {
//            errors.add("Error validating metadata group: " + e.getMessage());
//        }
//    }
//
//    private boolean isEmpty(Collection<?> collection) {
//        return collection == null || collection.isEmpty();
//    }
}
