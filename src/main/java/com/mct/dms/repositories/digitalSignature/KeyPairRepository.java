package com.mct.dms.repositories.digitalSignature;

import com.mct.dms.entities.digitalSignature.KeyPairEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KeyPairRepository extends JpaRepository<KeyPairEntity, Long> {

    Optional<KeyPairEntity> findByUserEmail(String userEmail);

    Optional<KeyPairEntity> findByUserId(Long userId);
}
