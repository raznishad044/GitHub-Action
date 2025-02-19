package com.mct.dms.controller;

import com.mct.dms.entities.AutomationWorkflowTemplate;
import com.mct.dms.repositories.AutomationWorkflowTemplateRepository;
import com.mct.dms.requestDto.AutomationAssignWorkflowRequest;
import com.mct.dms.requestDto.AutomationWorkflowRequest;
import com.mct.dms.requestDto.AutomationHandleUserActionRequest;
import com.mct.dms.responseDto.AutomaticUserHandleResponse;
import com.mct.dms.responseDto.AutomationWorkflowResponse;
import com.mct.dms.services.AutomationWorkflowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/automationWorkflow")
public class AutomationWorkflowController {

    @Autowired
    private AutomationWorkflowService service;


    @GetMapping("/getTemplate")
    public ResponseEntity<List<AutomationWorkflowTemplate>> getAllWorkflowTemplates() {
        List<AutomationWorkflowTemplate> templates = service.getAllWorkflowTemplates();
        return ResponseEntity.ok(templates);
    }

    @PostMapping("/createTemplate")
    public ResponseEntity<AutomationWorkflowResponse> createWorkflowTemplate(@RequestBody AutomationWorkflowRequest request) {
        AutomationWorkflowResponse response = service.createWorkflowTemplate(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/assign")
    public ResponseEntity<AutomationWorkflowResponse> assignWorkflowToDocument(
            @RequestParam(required = false) Long documentId,
            @RequestParam Long workflowTemplateId,
            @RequestParam Long initiatorUserId,
            @RequestParam(required = false) MultipartFile file,
            @RequestParam(required = false) Long folderId) {
        try {
            AutomationAssignWorkflowRequest request = new AutomationAssignWorkflowRequest(
                    documentId, workflowTemplateId, initiatorUserId, file,folderId);

            AutomationWorkflowResponse response = service.assignWorkflowToDocument(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new AutomationWorkflowResponse("Error: " + e.getMessage(), "Failed"));
        }
    }

    @PostMapping("/handleUserAction")
    public ResponseEntity<AutomaticUserHandleResponse> handleUserAction(@RequestBody AutomationHandleUserActionRequest request) {
        AutomaticUserHandleResponse response = service.handleUserAction(request);
        return ResponseEntity.ok(response);
    }

 @PutMapping("/edit/{templateId}")
    public ResponseEntity<AutomationWorkflowResponse> editWorkflowTemplate(
            @PathVariable Long templateId,
            @RequestBody AutomationWorkflowRequest request) {
        AutomationWorkflowResponse response = service.editWorkflowTemplate(templateId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete/{templateId}")
    public ResponseEntity<AutomationWorkflowResponse> deleteWorkflowTemplate(@PathVariable Long templateId) {
        AutomationWorkflowResponse response = service.deleteWorkflowTemplate(templateId);
        return ResponseEntity.ok(response);
    }
}
