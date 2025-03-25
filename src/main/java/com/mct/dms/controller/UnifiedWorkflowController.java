package com.mct.dms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.entities.ManualWorkflowStatus;
import com.mct.dms.requestDto.UnifiedStatusUpdateRequest;
import com.mct.dms.requestDto.UnifiedWorkflowRequest;
import com.mct.dms.responseDto.ManualWorkflowResponse;
import com.mct.dms.services.UnifiedWorkflowService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import lombok.extern.slf4j.Slf4j;

@RestController
@Slf4j
@RequestMapping("/workflow")
public class UnifiedWorkflowController {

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

    @GetMapping("/status")
    public List<ManualWorkflowStatus> getWorkflowsByInitiator(@RequestParam String initiatedBy) {
        return unifiedWorkflowService.getWorkflowsByInitiator(initiatedBy);
    }

}
