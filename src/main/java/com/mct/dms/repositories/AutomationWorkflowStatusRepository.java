package com.mct.dms.repositories;

import com.mct.dms.entities.AutomationWorkflowStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AutomationWorkflowStatusRepository extends JpaRepository<AutomationWorkflowStatus,Long> {

    Optional<AutomationWorkflowStatus> findByDocumentIdAndWorkflowType(Long documentId, String workflowType);

    List<AutomationWorkflowStatus> findByInitiatedBy(String initiatedBy);
}
