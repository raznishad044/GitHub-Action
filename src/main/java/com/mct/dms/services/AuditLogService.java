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

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogService.class);

    @Autowired
    private AuditLogRepository auditLogRepository;


    public void logAction(String action, String entityType, Long entityId, String userEmail) {
        AuditLog auditLog = new AuditLog();
        auditLog.setAction(action);
        auditLog.setEntityType(entityType);
        auditLog.setEntityId(entityId);
        auditLog.setUserEmail(userEmail);
        auditLog.setTimestamp(LocalDateTime.now());
        auditLogRepository.save(auditLog);

        String fileMessage = String.format(
                "User: %s | Action: %s | EntityType: %s | Time: %s",
                userEmail, action, entityType, auditLog.getTimestamp()
        );
        AuditFileLogger.log(fileMessage);
    }

    public List<AuditLogResponseDto> getLogsByEntityType(String entityType) {
        List<AuditLog> logs = auditLogRepository.findByEntityType(entityType);
        return toDtoList(logs);
    }

    public List<AuditLogResponseDto> getLogsByUserEmail(String userEmail) {
        log.info("Fetching logs by user email: {}", userEmail);
        List<AuditLog> logs = auditLogRepository.findByUserEmail(userEmail);
        return toDtoList(logs);
    }

    public List<AuditLogResponseDto> getAll() {
        log.info("Fetching all audit logs.");
        return toDtoList(auditLogRepository.findAll());
    }

    public List<AuditLogResponseDto> getLogsByEntityTypeAndUserEmail(String entityType, String userEmail) {
        log.info("Fetching logs by entity type: {} and user email: {}", entityType, userEmail);
        return toDtoList(auditLogRepository.findByEntityTypeAndUserEmail(entityType, userEmail));
    }

    public List<AuditLogResponseDto> getLogsByTimeRange(LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Fetching audit logs from {} to {}", startDate, endDate);
        return toDtoList(auditLogRepository.findByTimestampBetween(startDate, endDate));
    }

    public List<AuditLogResponseDto> getLogsByUserAndTimeRange(String userEmail, LocalDateTime startDate, LocalDateTime endDate) {
        log.info("Fetching logs for user: {} between {} and {}", userEmail, startDate, endDate);
        return toDtoList(auditLogRepository.findByUserEmailAndTimestampBetween(userEmail, startDate, endDate));
    }

    public List<AuditLog> getAuditLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return auditLogRepository.findByDateRange(startDate, endDate);
    }

    public List<AuditLogResponseDto> getLogsByFilters(String entityType, String userEmail, LocalDateTime startDate, LocalDateTime endDate) {
        List<AuditLog> logs = auditLogRepository.findByEntityTypeAndUserEmailAndDateRange(entityType, userEmail, startDate, endDate);
        return toDtoList(logs);
    }

    public List<AuditLogResponseDto> getLogs(String entityType, String userEmail, LocalDateTime startDate, LocalDateTime endDate) {
        List<AuditLog> logs;
        if (entityType != null && userEmail != null) {
            logs = auditLogRepository.findByEntityTypeAndUserEmailAndDateRange(entityType, userEmail, startDate, endDate);
        } else if (userEmail != null) {
            logs = auditLogRepository.findByUserEmailAndDateRange(userEmail, startDate, endDate);
        } else {
            logs = auditLogRepository.findByDateRange(startDate, endDate);
        }
        return toDtoList(logs);
    }

    @Scheduled(cron = "0 0 0 * * ?") // Runs daily at midnight
    public void deleteOldLogs() {
        LocalDateTime cutoffDate = LocalDateTime.now().minusYears(10);
        log.info("Deleting audit logs older than: {}", cutoffDate);
        auditLogRepository.deleteLogsOlderThan(cutoffDate);
        log.info("Old audit logs deleted successfully.");
    }

    private List<AuditLogResponseDto> toDtoList(List<AuditLog> logs) {
        return logs.stream().map(this::toDto).collect(Collectors.toList());
    }

    private AuditLogResponseDto toDto(AuditLog log) {
        if (log == null) {
            return null;
        }
        AuditLogResponseDto dto = new AuditLogResponseDto();
        dto.setId(log.getId());
        dto.setAction(log.getAction());
        dto.setEntityType(log.getEntityType());
        dto.setEntityId(log.getEntityId());
        dto.setUserEmail(log.getUserEmail());
        dto.setTimestamp(log.getTimestamp());
        return dto;
    }

}
