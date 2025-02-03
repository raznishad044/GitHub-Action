package com.mct.dms.repositories;

import com.mct.dms.entities.AutomationWorkflowTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AutomationWorkflowTemplateRepository extends JpaRepository<AutomationWorkflowTemplate,Long> {

    AutomationWorkflowTemplate getByRuleName(String ruleName);


    AutomationWorkflowTemplate findByRuleName(String ruleName);


    @Query("SELECT a FROM AutomationWorkflowTemplate a")
    List<AutomationWorkflowTemplate> findAllTemplates();
}
