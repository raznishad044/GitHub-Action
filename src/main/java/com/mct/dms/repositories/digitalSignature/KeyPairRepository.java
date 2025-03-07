package com.mct.dms.repositories.digitalSignature;

import com.mct.dms.entities.digitalSignature.KeyPairEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KeyPairRepository extends JpaRepository<KeyPairEntity, Long> {
}
