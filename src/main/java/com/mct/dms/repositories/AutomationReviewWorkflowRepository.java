package com.mct.dms.repositories;

import com.mct.dms.entities.AutomationReviewer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutomationReviewWorkflowRepository extends JpaRepository<AutomationReviewer,Long> {
}
