//package com.mct.dms.controller;
//
//import com.mct.dms.requestDto.AutomationWorkflowRequest;
//import com.mct.dms.services.AutomationWorkflowService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/automationWorkflow")
//public class AutomationWorkflowController {
//
//
//    @Autowired
//    private AutomationWorkflowService service;
//
//
//    @PostMapping("/create")
//    public ResponseEntity<String> createWorkflowTemplate(@RequestBody AutomationWorkflowRequest request) {
//        try {
//            service.createWorkflowTemplate(
//                    request.getRuleName(),
//                    request.getWorkflowType(),
//                    request.getWorkflowProcessType(),
//                    request.getUserIds()
//            );
//            return ResponseEntity.ok("Workflow template created successfully.");
//        } catch (RuntimeException e) {
//            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
//        }
//    }
//    @PostMapping("/assign")
//    public ResponseEntity<String> assignWorkflowToDocument(
//            @RequestParam Long documentId,
//            @RequestParam String ruleName) {
//        try {
//            service.assignWorkflowToDocument(documentId, ruleName);
//            return ResponseEntity.ok("Workflow assigned successfully.");
//        } catch (RuntimeException e) {
//            return ResponseEntity.badRequest().body("Error: " + e.getMessage());
//        }
//    }
//}
