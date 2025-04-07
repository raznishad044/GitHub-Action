package com.mct.dms.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mct.dms.entities.AutomationWorkflowTemplate;

public interface AutomationWorkflowTemplateRepository extends JpaRepository<AutomationWorkflowTemplate,Long> {

    AutomationWorkflowTemplate getByRuleName(String ruleName);


    AutomationWorkflowTemplate findByRuleName(String ruleName);


    @Query("SELECT a FROM AutomationWorkflowTemplate a")
    List<AutomationWorkflowTemplate> findAllTemplates();

  @Query("SELECT a FROM AutomationWorkflowTemplate a WHERE a.createdBy = :createdBy")
    List<AutomationWorkflowTemplate> findByCreatedBy(@Param("createdBy") String createdBy);

    @Query("SELECT w FROM AutomationWorkflowTemplate w JOIN w.users u WHERE u.id = :userId")
    List<AutomationWorkflowTemplate> findAllApprovalsByUserId(@Param("userId") Long userId);

    // @Query("SELECT a FROM AutomationWorkflowTemplate a WHERE a.createdBy = :createdBy")
    // List<AutomationWorkflowTemplate> findByCreatedBy(@Param("createdBy") String createdBy);

}
