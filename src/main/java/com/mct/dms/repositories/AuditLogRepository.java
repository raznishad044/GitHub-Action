package com.mct.dms.repositories;

import com.mct.dms.entities.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog,Long> {
    List<AuditLog> findByEntityType(String entityType);

    List<AuditLog> findByUserEmail(String userEmail);

    List<AuditLog> findByEntityTypeAndUserEmail(String entityType, String userEmail);
}
