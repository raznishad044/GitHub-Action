package com.mct.dms.repositories;

import com.mct.dms.entities.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog,Long> {


        List<AuditLog> findByEntityType(String entityType);

        List<AuditLog> findByUserEmail(String userEmail);

        List<AuditLog> findByEntityTypeAndUserEmail(String entityType, String userEmail);

        List<AuditLog> findByTimestampBetween(LocalDateTime startDate, LocalDateTime endDate);

        List<AuditLog> findByUserEmailAndTimestampBetween(String userEmail, LocalDateTime startDate, LocalDateTime endDate);

        // Custom method to delete old logs
        @Transactional
        @Modifying
        @Query("DELETE FROM AuditLog a WHERE a.timestamp < :cutoffDate")
        void deleteLogsOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);

        // Custom method to get logs between date range (similar to findByTimestampBetween but if you need)
        @Query("SELECT a FROM AuditLog a WHERE a.timestamp BETWEEN :startDate AND :endDate")
        List<AuditLog> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

        // Custom method combining entityType + userEmail + date range
        @Query("SELECT a FROM AuditLog a WHERE a.entityType = :entityType AND a.userEmail = :userEmail AND a.timestamp BETWEEN :startDate AND :endDate")
        List<AuditLog> findByEntityTypeAndUserEmailAndDateRange(
                @Param("entityType") String entityType,
                @Param("userEmail") String userEmail,
                @Param("startDate") LocalDateTime startDate,
                @Param("endDate") LocalDateTime endDate
        );

        // Custom method combining userEmail + date range (alternative name)
        @Query("SELECT a FROM AuditLog a WHERE a.userEmail = :userEmail AND a.timestamp BETWEEN :startDate AND :endDate")
        List<AuditLog> findByUserEmailAndDateRange(
                @Param("userEmail") String userEmail,
                @Param("startDate") LocalDateTime startDate,
                @Param("endDate") LocalDateTime endDate
        );


//    List<AuditLog> findByEntityType(String entityType);
//
//    List<AuditLog> findByUserEmail(String userEmail);
//
//    List<AuditLog> findByEntityTypeAndUserEmail(String entityType, String userEmail);
//
//    @Transactional
//    @Modifying
//    @Query("DELETE FROM AuditLog a WHERE a.timestamp < :cutoffDate")
//    void deleteLogsOlderThan(LocalDateTime cutoffDate);
//
//    @Query("SELECT a FROM AuditLog a WHERE a.timestamp BETWEEN :startDate AND :endDate")
//    List<AuditLog> findByTimestampBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
//
//    @Query("SELECT a FROM AuditLog a WHERE a.userEmail = :userEmail AND a.timestamp BETWEEN :startDate AND :endDate")
//    List<AuditLog> findByUserEmailAndTimestampBetween(
//            @Param("userEmail") String userEmail,
//            @Param("startDate") LocalDateTime startDate,
//            @Param("endDate") LocalDateTime endDate
//    );
//
//    @Query("SELECT a FROM AuditLog a WHERE a.timestamp BETWEEN :startDate AND :endDate")
//    List<AuditLog> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
//
//
//    @Query("SELECT a FROM AuditLog a WHERE a.entityType = :entityType " +
//            "AND a.userEmail = :userEmail " +
//            "AND a.timestamp BETWEEN :startDate AND :endDate")
//    List<AuditLog> findByEntityTypeAndUserEmailAndDateRange(
//            @Param("entityType") String entityType,
//            @Param("userEmail") String userEmail,
//            @Param("startDate") LocalDateTime startDate,
//            @Param("endDate") LocalDateTime endDate);
//
//    @Query("SELECT a FROM AuditLog a WHERE a.userEmail = :userEmail " +
//            "AND a.timestamp BETWEEN :startDate AND :endDate")
//    List<AuditLog> findByUserEmailAndDateRange(
//            @Param("userEmail") String userEmail,
//            @Param("startDate") LocalDateTime startDate,
//            @Param("endDate") LocalDateTime endDate);

}
