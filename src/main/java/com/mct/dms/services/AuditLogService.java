package com.mct.dms.services;

import com.mct.dms.entities.AuditLog;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.AuditLogRepository;
import com.mct.dms.responseDto.AuditLogResponseDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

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
        log.setTimestamp(LocalDateTime.now());
        auditLogRepository.save(log);
    }

    public List<AuditLogResponseDto> getLogsByEntityType(String entityType) {
        List<AuditLog> logs = auditLogRepository.findByEntityType(entityType);
        return logs.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public List<AuditLogResponseDto> getLogsByUserEmail(String userEmail) {
        List<AuditLog> logs = auditLogRepository.findByUserEmail(userEmail);
        return logs.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    public List<AuditLogResponseDto> getAll() {
        List<AuditLog> logs = auditLogRepository.findAll();
        return logs.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    private AuditLogResponseDto convertToDto(AuditLog log) {
        return new AuditLogResponseDto(
                log.getId(),
                log.getAction(),
                log.getEntityType(),
                log.getEntityId(),
                log.getUserEmail()
        );
    }
}
