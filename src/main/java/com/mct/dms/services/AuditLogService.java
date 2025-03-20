package com.mct.dms.services;

import com.mct.dms.entities.AuditLog;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.AuditLogRepository;
import com.mct.dms.responseDto.AuditLogResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
@Slf4j
@Service
public class AuditLogService {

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
        calendar.add(Calendar.MONTH, -1); // Subtract one month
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



    

}
