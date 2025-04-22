package com.mct.dms.services;

import com.mct.dms.entities.AuditFileLogger;
import com.mct.dms.entities.AuditLog;
import com.mct.dms.repositories.AuditLogRepository;
import com.mct.dms.responseDto.AuditLogResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    @Autowired
    private AuditLogRepository auditLogRepository;

    public void logAction(String action, String entityType, Long entityId, String userEmail) {
        AuditLog log = new AuditLog();
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setUserEmail(userEmail);
        log.setTimestamp(new Date());
        auditLogRepository.save(log);
        String fileMessage = String.format("User: %s | Action: %s | EntityType: %s | Time: %s",
                userEmail, action, entityType, LocalDateTime.now());
        AuditFileLogger.log(fileMessage);

    }

    public List<AuditLogResponseDto> getLogsByEntityType(String entityType) {
        List<AuditLog> logs = auditLogRepository.findByEntityType(entityType);
        return logs.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public List<AuditLogResponseDto> getLogsByUserEmail(String userEmail) {
        log.info("Fetching logs by user email: {}", userEmail);
        List<AuditLog> logs = auditLogRepository.findByUserEmail(userEmail);
        if (logs.isEmpty()) {
            log.warn("No logs found for user email: {}", userEmail);
        }
        return logs.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public List<AuditLogResponseDto> getAll() {
        log.info("Fetching all audit logs.");
        List<AuditLog> auditLogs = auditLogRepository.findAll();
        if (auditLogs.isEmpty()) {
            log.warn("No audit logs found.");
        }
        return auditLogs.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<AuditLogResponseDto> getLogsByEntityTypeAndUserEmail(String entityType, String userEmail) {
        log.info("Fetching logs by entity type: {} and user email: {}", entityType, userEmail);
        List<AuditLog> logs = auditLogRepository.findByEntityTypeAndUserEmail(entityType, userEmail);
        if (logs.isEmpty()) {
            log.warn("No logs found for entity type: {} and user email: {}", entityType, userEmail);
        }
        return logs.stream().map(this::convertToDto).collect(Collectors.toList());
    }


    private AuditLogResponseDto convertToDto(AuditLog logEntity) {
        if (logEntity == null) {
            log.error("AuditLog is null, cannot convert to DTO.");
            return null;
        }

        return new AuditLogResponseDto(
                logEntity.getId(),
                logEntity.getAction(),
                logEntity.getEntityType(),
                logEntity.getEntityId(),
                logEntity.getUserEmail(),
                logEntity.getTimestamp()
        );
    }

    @Scheduled(cron = "0 0 0 * * ?") // Runs daily at midnight
    public void deleteOldLogs() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, -10); // Subtract 10 years
        Date cutoffDate = calendar.getTime();

        log.info("Deleting audit logs older than: {}", cutoffDate);
        auditLogRepository.deleteLogsOlderThan(cutoffDate);
        log.info("Old audit logs deleted successfully.");
    }


    public List<AuditLogResponseDto> getLogsByTimeRange(Date startDate, Date endDate) {
        log.info("Fetching audit logs from {} to {}", startDate, endDate);
        
        List<AuditLog> logs = auditLogRepository.findByTimestampBetween(startDate, endDate);
        
        if (logs.isEmpty()) {
            log.warn("No audit logs found in the given time range.");
        }
        
        return logs.stream()
                   .map(this::convertToDto)
                   .collect(Collectors.toList());
    }

    public List<AuditLogResponseDto> getLogsByUserAndTimeRange(String userEmail, Date startDate, Date endDate) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

        log.info("Fetching logs for user: {} from {} to {}",
                userEmail, dateFormat.format(startDate), dateFormat.format(endDate));

        List<AuditLog> logs = auditLogRepository.findByUserEmailAndTimestampBetween(userEmail, startDate, endDate);

        if (logs.isEmpty()) {
            log.warn("No audit logs found for user {} in the given date range.", userEmail);
        }

        return logs.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<AuditLog> getAuditLogsByDateRange(Date startDate, Date endDate) {
        return auditLogRepository.findByDateRange(startDate, endDate);
    }

    public List<AuditLogResponseDto> getLogsByFilters(String entityType, String userEmail, Date startDate, Date endDate) {
        List<AuditLog> logs = auditLogRepository.findByEntityTypeAndUserEmailAndDateRange(entityType, userEmail, startDate, endDate);
        return logs.stream().map(this::toDto).collect(Collectors.toList());
    }

    private AuditLogResponseDto toDto(AuditLog log) {
        AuditLogResponseDto dto = new AuditLogResponseDto();
        dto.setId(log.getId());
        dto.setEntityType(log.getEntityType());
        dto.setUserEmail(log.getUserEmail());
        dto.setAction(log.getAction());
        dto.setTimestamp(log.getTimestamp());
        return dto;
    }

    public List<AuditLogResponseDto> getLogsByUserEmailAndDateRange(String userEmail, Date startDate, Date endDate) {
        List<AuditLog> logs = auditLogRepository.findByUserEmailAndDateRange(userEmail, startDate, endDate);
        return logs.stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<AuditLogResponseDto> getLogs(String entityType, String userEmail, Date startDate, Date endDate) {
        List<AuditLog> logs;

        if (entityType != null && userEmail != null) {
            logs = auditLogRepository.findByEntityTypeAndUserEmailAndDateRange(entityType, userEmail, startDate, endDate);
        } else if (userEmail != null) {
            logs = auditLogRepository.findByUserEmailAndDateRange(userEmail, startDate, endDate);
        } else {
            logs = auditLogRepository.findByDateRange(startDate, endDate);
        }

        return logs.stream().map(this::toDto).collect(Collectors.toList());
    }




}
