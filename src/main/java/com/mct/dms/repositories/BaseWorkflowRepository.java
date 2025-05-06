package com.mct.dms.repositories;

import com.mct.dms.entities.BaseWorkflow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BaseWorkflowRepository extends JpaRepository<BaseWorkflow, Long>{

    Optional<BaseWorkflow> findByDocumentId(Long documentId);

    List<BaseWorkflow> findByInitiatedBy(String initiatedBy);

    List<BaseWorkflow> findByDocumentIdAndWorkflowType(Long documentId, String workflowType);


}
