package com.mct.dms.repositories;

import com.mct.dms.dto.UserAssignAutomationDto;
import com.mct.dms.entities.AutomationUserAssignWorkflow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AutomationUserAssignWorkflowRepository extends JpaRepository<AutomationUserAssignWorkflow,Long> {

    List<AutomationUserAssignWorkflow> findByUserId(Long userId);

    // Method to find an assignment by documentId and userId
    Optional<AutomationUserAssignWorkflow> findByDocumentIdAndUserId(Long documentId, Long userId);

//    @Query("SELECT new com.mct.dms.dto.UserAssignmentDto(a.id, a.workflowName, a.documentId, d.fileName, a.initiatedBy, a.status) " +
//            "FROM AutomationUserAssignWorkflow a JOIN DocumentEntity d ON a.documentId = d.id " +
//            "WHERE a.user.id = :userId")
//    List<UserAssignAutomationDto> findUserAssignmentsWithDocumentName(@Param("userId") Long userId);
}
