package com.mct.dms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.enumerator.WorkflowType;
import com.mct.dms.services.UnifiedWorkflowService;

@RestController
@RequestMapping("/workflow")
public class WorkflowUnifiedController {

     @Autowired
    private UnifiedWorkflowService unifiedWorkflowService;

    @PostMapping("/process")
    public void processWorkflow(@RequestParam WorkflowType workflowType, @RequestParam boolean isSerial,
                                @RequestParam Long initiatorId, @RequestParam Long documentId, 
                                @RequestParam List<Long> userIds,@RequestParam String comments) {
        unifiedWorkflowService.processWorkflow(workflowType, isSerial, initiatorId, documentId, userIds,comments);
    }

    @PostMapping("/status-update")
    public void processStatusUpdate(@RequestParam Long documentId, @RequestParam Long userId, 
                                    @RequestParam String status, @RequestParam String comments) {
        unifiedWorkflowService.processStatusUpdate(documentId, userId, status, comments);
    }

}
