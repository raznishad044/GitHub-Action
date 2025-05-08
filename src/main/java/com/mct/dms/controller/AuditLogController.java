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

import java.time.LocalDate;
import java.time.LocalDateTime;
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
            return ResponseEntity.ok(auditLogService.getLogsByEntityType(entityType));
        } catch (Exception e) {
            log.error("Error fetching logs by entity type", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user-email/{userEmail}")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByUserEmail(@PathVariable String userEmail) {
        try {
            return ResponseEntity.ok(auditLogService.getLogsByUserEmail(userEmail));
        } catch (Exception e) {
            log.error("Error fetching logs by user email", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/all")
    public ResponseEntity<List<AuditLogResponseDto>> getAllAuditLogs() {
        try {
            return ResponseEntity.ok(auditLogService.getAll());
        } catch (Exception e) {
            log.error("Error fetching all logs", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByEntityTypeAndUserEmail(
            @RequestParam String entityType,
            @RequestParam String userEmail) {
        try {
            return ResponseEntity.ok(auditLogService.getLogsByEntityTypeAndUserEmail(entityType, userEmail));
        } catch (Exception e) {
            log.error("Error fetching logs by entity type and user email", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/by-time-range")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByTimeRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate) {
        try {
            return ResponseEntity.ok(auditLogService.getLogsByTimeRange(startDate, endDate));
        } catch (Exception e) {
            log.error("Error fetching logs by time range", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/user-date-range")
    public ResponseEntity<List<AuditLogResponseDto>> getLogsByUserAndTimeRange(
            @RequestParam String userEmail,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate) {
        try {
            return ResponseEntity.ok(auditLogService.getLogsByUserAndTimeRange(userEmail, startDate, endDate));
        } catch (Exception e) {
            log.error("Error fetching logs by user and date range", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/all/by-date-range")
    public ResponseEntity<List<AuditLog>> getAuditLogsByDateRange(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate) {
        try {
            return ResponseEntity.ok(auditLogService.getAuditLogsByDateRange(startDate, endDate));
        } catch (Exception e) {
            log.error("Error fetching all logs by date range", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<List<AuditLogResponseDto>> getLogs(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String userEmail,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        try {
            List<AuditLogResponseDto> logs = auditLogService.getLogs(entityType, userEmail, startDate.atStartOfDay(), endDate.atTime(23, 59, 59));
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            log.error("Error fetching audit logs", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
