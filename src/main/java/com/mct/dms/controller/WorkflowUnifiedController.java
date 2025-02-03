package com.mct.dms.controller;

import com.mct.dms.requestDto.UnifiedStatusUpdateRequest;
import com.mct.dms.requestDto.UnifiedWorkflowRequest;
import com.mct.dms.responseDto.AutomationWorkflowResponse;
import com.mct.dms.responseDto.ManualWorkflowResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mct.dms.services.UnifiedWorkflowService;

@RestController
@RequestMapping("/workflow")
public class WorkflowUnifiedController {

     @Autowired
    private UnifiedWorkflowService unifiedWorkflowService;



    @PostMapping("/process")
    public ResponseEntity<ManualWorkflowResponse> processWorkflow(@RequestBody UnifiedWorkflowRequest request) {
        ManualWorkflowResponse response = unifiedWorkflowService.processWorkflow(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/update-status")
    public ResponseEntity<ManualWorkflowResponse> updateStatus(@RequestBody UnifiedStatusUpdateRequest request) {
        ManualWorkflowResponse response = unifiedWorkflowService.processStatusUpdate(request);
        return ResponseEntity.ok(response);
    }

}
