package com.mct.dms.repositories;

import com.mct.dms.entities.AutomationApproval;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AutomationApprovalWorkflowRepository extends JpaRepository<AutomationApproval,Long> {

    List<AutomationApproval> findByDocument(DocumentEntity document);
    AutomationApproval getByDocumentAndApprover(DocumentEntity document, User approver);
}



