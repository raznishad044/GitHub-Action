package com.mct.dms.controller;


import java.util.List;

import com.mct.dms.dto.AutomationWorkflowTemplateDto;
import com.mct.dms.dto.UserAssignAutomationDto;
import com.mct.dms.entities.AutomationWorkflowStatus;
import com.mct.dms.entities.AutomationWorkflowTemplate;
import com.mct.dms.requestDto.AutomationAssignWorkflowRequest;
import com.mct.dms.requestDto.AutomationWorkflowRequest;
import com.mct.dms.requestDto.AutomationHandleUserActionRequest;
import com.mct.dms.responseDto.AutomaticUserHandleResponse;
import com.mct.dms.responseDto.AutomationWorkflowResponse;
import com.mct.dms.services.AutomationWorkflowService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.extern.slf4j.Slf4j;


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
            return ResponseEntity.status(500).body(null);
        }
    }

    @PostMapping("/createTemplate")
    public ResponseEntity<AutomationWorkflowResponse> createWorkflowTemplate(@RequestBody AutomationWorkflowRequest request) {
        AutomationWorkflowResponse response = automationWorkflowService.createWorkflowTemplate(request);
        return ResponseEntity.ok(response);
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
        AutomaticUserHandleResponse response = automationWorkflowService.handleUserAction(request);
        return ResponseEntity.ok(response);
    }

 @PutMapping("/edit/{templateId}")
    public ResponseEntity<AutomationWorkflowResponse> editWorkflowTemplate(
            @PathVariable Long templateId,
            @RequestBody AutomationWorkflowRequest request) {
        AutomationWorkflowResponse response = automationWorkflowService.editWorkflowTemplate(templateId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete/{templateId}")
    public ResponseEntity<AutomationWorkflowResponse> deleteWorkflowTemplate(@PathVariable Long templateId) {
        AutomationWorkflowResponse response = automationWorkflowService.deleteWorkflowTemplate(templateId);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/get/{userId}")
    public ResponseEntity<List<UserAssignAutomationDto>> getUserAssignments(@PathVariable Long userId) {
        List<UserAssignAutomationDto> userAssignments = automationWorkflowService.getUserAssignments(userId);
        return ResponseEntity.ok(userAssignments);
    }

    //this api for getting data with workflowTemplate and users based on workflowTemplateId
    @GetMapping("/{workflowTemplateId}")
    public ResponseEntity<AutomationWorkflowTemplate> getWorkflowTemplateById(@PathVariable Long workflowTemplateId) {
        AutomationWorkflowTemplate template = automationWorkflowService.getWorkflowTemplateById(workflowTemplateId);
        return ResponseEntity.ok(template);
    }

    @GetMapping("/count-documents/{workflowTemplateId}")
    public ResponseEntity<Long> countDocumentsUsingWorkflow(@PathVariable Long workflowTemplateId) {
        log.info("Received request to count documents using workflow template ID: {}", workflowTemplateId);
        long count = automationWorkflowService.countDocumentsUsingWorkflow(workflowTemplateId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/user/{createdBy}")
    public ResponseEntity<List<AutomationWorkflowTemplateDto>> getWorkflowsByCreatedBy(@PathVariable String createdBy) {
        List<AutomationWorkflowTemplateDto> workflows = automationWorkflowService.getWorkflowsByCreatedBy(createdBy);
        return ResponseEntity.ok(workflows);
    }

    @GetMapping("/get/status")
    public List<AutomationWorkflowStatus> getWorkflowsByInitiator(@RequestParam String initiatedBy) {
        return automationWorkflowService.getWorkflowsByInitiator(initiatedBy);
    }

}
