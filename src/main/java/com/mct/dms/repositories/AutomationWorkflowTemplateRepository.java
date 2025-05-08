package com.mct.dms.repositories;

import com.mct.dms.entities.AutomationWorkflowTemplate;
import com.mct.dms.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AutomationWorkflowTemplateRepository extends JpaRepository<AutomationWorkflowTemplate,Long> {

    AutomationWorkflowTemplate getByRuleName(String ruleName);


    AutomationWorkflowTemplate findByRuleName(String ruleName);


    @Query("SELECT a FROM AutomationWorkflowTemplate a")
    List<AutomationWorkflowTemplate> findAllTemplates();

  @Query("SELECT a FROM AutomationWorkflowTemplate a WHERE a.createdBy = :createdBy")
    List<AutomationWorkflowTemplate> findByCreatedBy(@Param("createdBy") String createdBy);

    @Query("SELECT w FROM AutomationWorkflowTemplate w JOIN w.users u WHERE u.id = :userId")
    List<AutomationWorkflowTemplate> findAllApprovalsByUserId(@Param("userId") Long userId);

    List<AutomationWorkflowTemplate> findAllByUsersContaining(User user);


    // @Query("SELECT a FROM AutomationWorkflowTemplate a WHERE a.createdBy = :createdBy")
    // List<AutomationWorkflowTemplate> findByCreatedBy(@Param("createdBy") String createdBy);

}
