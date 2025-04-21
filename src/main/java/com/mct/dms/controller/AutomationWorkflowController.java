package com.mct.dms.controller;


import com.mct.dms.dto.AutomationWorkflowTemplateDto;
import com.mct.dms.dto.UserAssignAutomationDto;
import com.mct.dms.entities.AutomationWorkflowStatus;
import com.mct.dms.entities.AutomationWorkflowTemplate;
import com.mct.dms.requestDto.AutomationAssignWorkflowRequest;
import com.mct.dms.requestDto.AutomationHandleUserActionRequest;
import com.mct.dms.requestDto.AutomationWorkflowRequest;
import com.mct.dms.responseDto.AutomaticUserHandleResponse;
import com.mct.dms.responseDto.AutomationWorkflowResponse;
import com.mct.dms.services.AutomationWorkflowService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


@RestController
@RequestMapping("/automationWorkflow")
@Slf4j
public class AutomationWorkflowController {

    @Autowired
    private AutomationWorkflowService automationWorkflowService;


    @GetMapping("/getTemplate")

    public ResponseEntity<List<AutomationWorkflowTemplateDto>> getAllWorkflowTemplates() {
        try {
            List<AutomationWorkflowTemplateDto> workflowTemplates = automationWorkflowService.getAllWorkflowTemplates();
            return ResponseEntity.ok(workflowTemplates);
        } catch (Exception e) {
            log.error("Error fetching with all automation workflow templates : {}", e.getMessage(), e);
            return ResponseEntity.status(500).body(null);
        }
    }

    @PostMapping("/createTemplate")
    public ResponseEntity<AutomationWorkflowResponse> createWorkflowTemplate(@RequestBody AutomationWorkflowRequest request) {
        try {
            AutomationWorkflowResponse response = automationWorkflowService.createWorkflowTemplate(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error creating workflow template: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AutomationWorkflowResponse("Error: " + e.getMessage(), "Failed"));
        }
    }

    @PostMapping("/assign")
    public ResponseEntity<AutomationWorkflowResponse> assignWorkflowToDocument(
            @RequestParam(required = false) Long documentId,
            @RequestParam Long workflowTemplateId,
            @RequestParam Long initiatorUserId,
            @RequestParam(required = false) MultipartFile file,
            @RequestParam(required = false) Long folderId) {

        log.info("Received request to assign workflow to document");
        log.debug("Request Parameters - documentId: {}, workflowTemplateId: {}, initiatorUserId: {}, folderId: {}",
                documentId, workflowTemplateId, initiatorUserId, folderId);

        if (file != null) {
            log.debug("File received - Name: {}, Size: {} bytes, Content Type: {}",
                    file.getOriginalFilename(), file.getSize(), file.getContentType());
        } else {
            log.debug("No file received in request.");
        }

        try {
            AutomationAssignWorkflowRequest request = new AutomationAssignWorkflowRequest(
                    documentId, workflowTemplateId, initiatorUserId, file, folderId);

            AutomationWorkflowResponse response = automationWorkflowService.assignWorkflowToDocument(request);
            log.info("Workflow successfully assigned to document with ID: {}", documentId);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error while assigning workflow to document: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AutomationWorkflowResponse("Error: " + e.getMessage(), "Failed"));
        }
    }

    @PostMapping("/handleUserAction")
    public ResponseEntity<AutomaticUserHandleResponse> handleUserAction(@RequestBody AutomationHandleUserActionRequest request) {
        try {
            AutomaticUserHandleResponse response = automationWorkflowService.handleUserAction(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error handling user action: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AutomaticUserHandleResponse(false, "Error: " + e.getMessage(), "Failed"));
        }
    }

    @PutMapping("/edit/{templateId}")
    public ResponseEntity<AutomationWorkflowResponse> editWorkflowTemplate(
            @PathVariable Long templateId,
            @RequestBody AutomationWorkflowRequest request) {
        try {
            AutomationWorkflowResponse response = automationWorkflowService.editWorkflowTemplate(templateId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error editing workflow template: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AutomationWorkflowResponse("Error: " + e.getMessage(), "Failed"));
        }
    }

    @DeleteMapping("/delete/{templateId}")
    public ResponseEntity<AutomationWorkflowResponse> deleteWorkflowTemplate(@PathVariable Long templateId) {
        try {
            AutomationWorkflowResponse response = automationWorkflowService.deleteWorkflowTemplate(templateId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error deleting workflow template: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AutomationWorkflowResponse("Error: " + e.getMessage(), "Failed"));
        }
    }

    @GetMapping("/get/{userId}")
    public ResponseEntity<List<UserAssignAutomationDto>> getUserAssignments(@PathVariable Long userId) {
        try {
            List<UserAssignAutomationDto> userAssignments = automationWorkflowService.getUserAssignments(userId);
            return ResponseEntity.ok(userAssignments);
        } catch (Exception e) {
            log.error("Error fetching user assignments: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    //this api for getting data with workflowTemplate and users based on workflowTemplateId
    @GetMapping("/{workflowTemplateId}")
    public ResponseEntity<AutomationWorkflowTemplate> getWorkflowTemplateById(@PathVariable Long workflowTemplateId) {
        try {
            AutomationWorkflowTemplate template = automationWorkflowService.getWorkflowTemplateById(workflowTemplateId);
            return ResponseEntity.ok(template);
        } catch (Exception e) {
            log.error("Error fetching workflow template by ID: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/count-documents/{workflowTemplateId}")
    public ResponseEntity<Long> countDocumentsUsingWorkflow(@PathVariable Long workflowTemplateId) {
        log.info("Received request to count documents using workflow template ID: {}", workflowTemplateId);
        try {
            long count = automationWorkflowService.countDocumentsUsingWorkflow(workflowTemplateId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            log.error("Error counting documents using workflow template: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/user/{createdBy}")
    public ResponseEntity<List<AutomationWorkflowTemplateDto>> getWorkflowsByCreatedBy(@PathVariable String createdBy) {
        try {
            List<AutomationWorkflowTemplateDto> workflows = automationWorkflowService.getWorkflowsByCreatedBy(createdBy);
            return ResponseEntity.ok(workflows);
        } catch (Exception e) {
            log.error("Error fetching workflows by creator: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/get/status")
    public ResponseEntity<List<AutomationWorkflowStatus>> getWorkflowsByInitiator(@RequestParam String initiatedBy) {
        try {
            List<AutomationWorkflowStatus> workflows = automationWorkflowService.getWorkflowsByInitiator(initiatedBy);
            return ResponseEntity.ok(workflows);
        } catch (Exception e) {
            log.error("Error fetching workflows by initiator: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}