package com.mct.dms.controller;

import com.mct.dms.entities.AuditLog;
import com.mct.dms.responseDto.AuditLogResponseDto;
import com.mct.dms.services.AuditLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/audit")
public class AuditLogController {

    @Autowired
    private AuditLogService auditLogService;

    @GetMapping("/entity-type/{entityType}")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByEntityType(@PathVariable String entityType) {
        try {
            List<AuditLogResponseDto> logs = auditLogService.getLogsByEntityType(entityType);
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            log.error("Error fetching report with entity type: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    @GetMapping("/user-email/{userEmail}")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByUserEmail(@PathVariable String userEmail) {
        try {
            List<AuditLogResponseDto> logs = auditLogService.getLogsByUserEmail(userEmail);
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            log.error("Error fetching report with user email: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<AuditLogResponseDto>> getAllAuditLogs() {
        try {
            List<AuditLogResponseDto> auditLogs = auditLogService.getAll();
            return ResponseEntity.ok(auditLogs);
        } catch (Exception e) {
            log.error("Error fetching with all report : {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByEntityTypeAndUserEmail(
            @RequestParam String entityType,
            @RequestParam String userEmail) {
        try {
            List<AuditLogResponseDto> logs = auditLogService.getLogsByEntityTypeAndUserEmail(entityType, userEmail);
            if (logs.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            log.error("Error fetching report with user email and entity type: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

       @GetMapping("/by-time-range")
          public List<AuditLogResponseDto> getLogsByTimeRange(@RequestParam String startDate, @RequestParam String endDate) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date start = dateFormat.parse(startDate);
            Date end = dateFormat.parse(endDate);
            
            return auditLogService.getLogsByTimeRange(start, end);
        } catch (Exception e) {
            log.error("Error fetching report with time range: {}", e.getMessage(), e);
            throw new RuntimeException("Invalid date format. Use yyyy-MM-dd.");
        }
    }


    @GetMapping("/user-date-range")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByUserAndTimeRange(
            @RequestParam String userEmail,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        try {
            return ResponseEntity.ok(auditLogService.getLogsByUserAndTimeRange(userEmail, startDate, endDate));
        } catch (Exception e) {
            log.error("Error fetching report with user email and time range: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/all/by-date-range")
    public ResponseEntity<List<AuditLog>> getAuditLogsByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        try {
            List<AuditLog> logs = auditLogService.getAuditLogsByDateRange(startDate, endDate);
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            log.error("Error fetching report with time range: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    @GetMapping("/user/search")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByFilters(
            @RequestParam String entityType,
            @RequestParam String userEmail,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        try {
            List<AuditLogResponseDto> logs = auditLogService.getLogsByFilters(entityType, userEmail, startDate, endDate);
            if (logs.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            log.error("Error fetching report with user email, entity type and time range with required all parametere : {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


//    @GetMapping("/user-email/date-range/{userEmail}")
//    public ResponseEntity<List<AuditLogResponseDto>> getLogsByUserEmailAndDateRange(
//            @PathVariable String userEmail,
//            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
//            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
//
//        List<AuditLogResponseDto> logs = auditLogService.getLogsByUserEmailAndDateRange(userEmail, startDate, endDate);
//
//        if (logs.isEmpty()) {
//            return ResponseEntity.noContent().build();
//        }
//        return ResponseEntity.ok(logs);
//    }

    @GetMapping("/audit-logs")
    public ResponseEntity<List<AuditLogResponseDto>> getLogs(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String userEmail,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        try {
            List<AuditLogResponseDto> logs = auditLogService.getLogs(entityType, userEmail, startDate, endDate);
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            log.error("Error fetching report with user email, entity type and time range : {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}
