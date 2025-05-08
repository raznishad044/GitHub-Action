package com.mct.dms.controller;

import com.mct.dms.entities.ManualWorkflowStatus;
import com.mct.dms.requestDto.UnifiedStatusUpdateRequest;
import com.mct.dms.requestDto.UnifiedWorkflowRequest;
import com.mct.dms.responseDto.ManualWorkflowResponse;
import com.mct.dms.services.UnifiedWorkflowService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@Slf4j
@RequestMapping("/workflow")
public class UnifiedWorkflowController {

     @Autowired
    private UnifiedWorkflowService unifiedWorkflowService;


     @PostMapping("/process")
     public ResponseEntity<ManualWorkflowResponse> processWorkflow(@RequestBody UnifiedWorkflowRequest request) {
         log.info("Received workflowType: {}, documentId: {}", request.getWorkflowType(), request.getDocumentId());

         if (request.getWorkflowType() == null) {
             log.error("WorkflowType is null for documentId: {}", request.getDocumentId());
             throw new IllegalArgumentException("WorkflowType must not be null");
         }
         try {
             ManualWorkflowResponse response = unifiedWorkflowService.processWorkflow(request);
             return ResponseEntity.ok(response);
         } catch (Exception e) {
             log.error("Error processing workflow: {}", e.getMessage(), e);
             return ResponseEntity.status(500).body(new ManualWorkflowResponse(false, "Error processing workflow", null));
         }
     }


    @PostMapping("/update-status")
    public ResponseEntity<ManualWorkflowResponse> updateStatus(@RequestBody UnifiedStatusUpdateRequest request) {
        try {
            ManualWorkflowResponse response = unifiedWorkflowService.processStatusUpdate(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error updating status: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(new ManualWorkflowResponse(false, "Error updating status", null));
        }
    }

    @GetMapping("/status")
    public ResponseEntity<List<ManualWorkflowStatus>> getWorkflowsByInitiator(@RequestParam String initiatedBy) {
        try {
            List<ManualWorkflowStatus> workflows = unifiedWorkflowService.getWorkflowsByInitiator(initiatedBy);
            return ResponseEntity.ok(workflows);
        } catch (Exception e) {
            log.error("Error fetching workflows by initiator: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(null);
        }
    }

}
