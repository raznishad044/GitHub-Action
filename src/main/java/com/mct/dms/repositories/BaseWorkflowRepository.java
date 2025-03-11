package com.mct.dms.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.BaseWorkflow;

public interface BaseWorkflowRepository extends JpaRepository<BaseWorkflow, Long>{

    Optional<BaseWorkflow> findByDocumentId(Long documentId);

    List<BaseWorkflow> findByInitiatedBy(String initiatedBy);

}
