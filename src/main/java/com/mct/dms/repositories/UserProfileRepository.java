package com.mct.dms.repositories;

import java.util.Optional;

import com.mct.dms.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.UserProfileEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserProfileRepository extends JpaRepository<UserProfileEntity, Long> {

    @Query("SELECT p FROM UserProfileEntity p WHERE p.user.id = :userId")
    UserProfileEntity findByUserId(@Param("userId") Long userId);


    @Query("SELECT p FROM UserProfileEntity p WHERE p.user.id = :userId")
    Optional<UserProfileEntity> findByUserIds(@Param("userId") Long userId);

}