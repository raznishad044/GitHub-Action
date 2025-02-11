package com.mct.dms.repositories;

import java.util.Optional;

import com.mct.dms.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.UserProfileEntity;

public interface UserProfileRepository extends JpaRepository<UserProfileEntity, Long> {

    Optional<User> findByUserId(Long userId);

}
