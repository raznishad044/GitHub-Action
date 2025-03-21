package com.mct.dms.repositories;

import com.mct.dms.entities.AuditLog;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @Query("SELECT a FROM AuditLog a WHERE a.timestamp BETWEEN :startDate AND :endDate")
    List<AuditLog> findByTimestampBetween(@Param("startDate") Date startDate, @Param("endDate") Date endDate);

    @Query("SELECT a FROM AuditLog a WHERE a.userEmail = :userEmail AND a.timestamp BETWEEN :startDate AND :endDate")
    List<AuditLog> findByUserEmailAndTimestampBetween(
            @Param("userEmail") String userEmail,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate
    );

    @Query("SELECT a FROM AuditLog a WHERE a.timestamp BETWEEN :startDate AND :endDate")
    List<AuditLog> findByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);


    @Query("SELECT a FROM AuditLog a WHERE a.entityType = :entityType " +
            "AND a.userEmail = :userEmail " +
            "AND a.timestamp BETWEEN :startDate AND :endDate")
    List<AuditLog> findByEntityTypeAndUserEmailAndDateRange(
            @Param("entityType") String entityType,
            @Param("userEmail") String userEmail,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

    @Query("SELECT a FROM AuditLog a WHERE a.userEmail = :userEmail " +
            "AND a.timestamp BETWEEN :startDate AND :endDate")
    List<AuditLog> findByUserEmailAndDateRange(
            @Param("userEmail") String userEmail,
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate);

}
