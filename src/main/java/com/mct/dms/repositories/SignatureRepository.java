package com.mct.dms.repositories;

import com.mct.dms.entities.SignatureEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SignatureRepository extends JpaRepository<SignatureEntity,Long> {

    SignatureEntity findByUserId(String userId);
}
