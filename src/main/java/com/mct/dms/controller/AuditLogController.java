package com.mct.dms.controller;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.entities.AuditLog;
import com.mct.dms.responseDto.AuditLogResponseDto;
import com.mct.dms.services.AuditLogService;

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

    @GetMapping("/search")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByEntityTypeAndUserEmail(
            @RequestParam String entityType,
            @RequestParam String userEmail) {
        List<AuditLogResponseDto> logs = auditLogService.getLogsByEntityTypeAndUserEmail(entityType, userEmail);
        if (logs.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(logs);
    }

       @GetMapping("/by-time-range")
          public List<AuditLogResponseDto> getLogsByTimeRange(@RequestParam String startDate, @RequestParam String endDate) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            Date start = dateFormat.parse(startDate);
            Date end = dateFormat.parse(endDate);
            
            return auditLogService.getLogsByTimeRange(start, end);
        } catch (Exception e) {
            throw new RuntimeException("Invalid date format. Use yyyy-MM-dd.");
        }
    }


    @GetMapping("/user-date-range")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByUserAndTimeRange(
            @RequestParam String userEmail,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
     //   log.info("Received request for logs: user={}, start={}, end={}",
        //        userEmail, dateFormat.format(startDate), dateFormat.format(endDate));

        return ResponseEntity.ok(auditLogService.getLogsByUserAndTimeRange(userEmail, startDate, endDate));
    }

    @GetMapping("/all/by-date-range")
    public ResponseEntity<List<AuditLog>> getAuditLogsByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {

        List<AuditLog> logs = auditLogService.getAuditLogsByDateRange(startDate, endDate);
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/user/search")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByFilters(
            @RequestParam String entityType,
            @RequestParam String userEmail,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {

        List<AuditLogResponseDto> logs = auditLogService.getLogsByFilters(entityType, userEmail, startDate, endDate);

        if (logs.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(logs);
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

        List<AuditLogResponseDto> logs = auditLogService.getLogs(entityType, userEmail, startDate, endDate);
        return ResponseEntity.ok(logs);
    }

}
