package com.mct.dms.repositories;

import com.mct.dms.entities.AutomationWorkflowTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AutomationWorkflowTemplateRepository extends JpaRepository<AutomationWorkflowTemplate,Long> {

    Optional<AutomationWorkflowTemplate> findByRuleName(String ruleName);
}
