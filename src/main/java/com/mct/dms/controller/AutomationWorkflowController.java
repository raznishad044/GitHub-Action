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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/assignToDocument")
    public ResponseEntity<AutomationWorkflowResponse> assignWorkflowToDocument(@RequestBody AutomationAssignWorkflowRequest request) {
        AutomationWorkflowResponse response = service.assignWorkflowToDocument(request);
        return ResponseEntity.ok(response);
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
