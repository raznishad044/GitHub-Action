package com.mct.dms.controller;

import com.mct.dms.entities.AuditLog;
import com.mct.dms.responseDto.AuditLogResponseDto;
import com.mct.dms.services.AuditLogService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/audit")
public class AuditLogController {

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/entity-type/{entityType}")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByEntityType(@PathVariable String entityType) {
        List<AuditLogResponseDto> logs = auditLogService.getLogsByEntityType(entityType);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/user-email/{userEmail}")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByUserEmail(@PathVariable String userEmail) {
        List<AuditLogResponseDto> logs = auditLogService.getLogsByUserEmail(userEmail);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/all")
    public ResponseEntity<List<AuditLogResponseDto>> getAllAuditLogs() {
        List<AuditLogResponseDto> auditLogs = auditLogService.getAll();
        return ResponseEntity.ok(auditLogs);
    }
}
