package com.mct.dms.repositories;

import com.mct.dms.entities.ManualWorkflowStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ManualWorkflowStatusRepository extends JpaRepository<ManualWorkflowStatus,Long> {

    Optional<ManualWorkflowStatus> findByDocumentId(Long documentId);

//    Optional<ManualWorkflowStatus> findByDocumentIdAndWorkflowType(Long documentId, String workflowType);


    List<ManualWorkflowStatus> findByDocumentIdAndWorkflowType(Long documentId, String workflowType);


    List<ManualWorkflowStatus> findByInitiatedBy(String initiatedBy);
}
