package com.mct.dms.repositories;

import com.mct.dms.entities.AutomationReviewer;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AutomationReviewWorkflowRepository extends JpaRepository<AutomationReviewer,Long> {


    List<AutomationReviewer> findByDocument(DocumentEntity document);
    AutomationReviewer getByDocumentAndReviewer(DocumentEntity document, User reviewer);
}
