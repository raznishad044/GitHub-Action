package com.mct.dms.repositories;

import com.mct.dms.entities.AuditLog;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Date;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog,Long> {
    List<AuditLog> findByEntityType(String entityType);

    List<AuditLog> findByUserEmail(String userEmail);

    List<AuditLog> findByEntityTypeAndUserEmail(String entityType, String userEmail);

    @Transactional
    @Modifying
    @Query("DELETE FROM AuditLog a WHERE a.timestamp < :cutoffDate")
    void deleteLogsOlderThan(Date cutoffDate);
}
