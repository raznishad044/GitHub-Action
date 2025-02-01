package com.mct.dms.repositories;

import com.mct.dms.entities.AutomationAcknowledge;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutomationAcknowledgeWorkflowRepository extends JpaRepository<AutomationAcknowledge,Long> {
}
