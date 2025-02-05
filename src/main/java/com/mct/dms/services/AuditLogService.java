package com.mct.dms.services;

import com.mct.dms.entities.AuditLog;
import com.mct.dms.entities.User;
import com.mct.dms.repositories.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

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
}
