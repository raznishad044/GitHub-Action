package com.mct.dms.repositories;

import com.mct.dms.entities.ActiveSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface ActiveSessionRepository extends JpaRepository<ActiveSession, Long> {

    Optional<ActiveSession> findByJwtToken(String jwtToken);

    @Query("SELECT a FROM ActiveSession a WHERE a.lastActivityAt < :expiryTime")
    List<ActiveSession> findSessionsInactiveSince(@Param("expiryTime") Date expiryTime);

    Optional<ActiveSession> findByUserId(Long userId);

    @Modifying
  //  @Query("DELETE FROM ActiveSession a WHERE a.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);


}
