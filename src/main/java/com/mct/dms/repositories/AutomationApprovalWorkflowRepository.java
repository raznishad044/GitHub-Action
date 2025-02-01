package com.mct.dms.repositories;

import com.mct.dms.entities.AutomationApproval;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutomationApprovalWorkflowRepository extends JpaRepository<AutomationApproval,Long> {
}
