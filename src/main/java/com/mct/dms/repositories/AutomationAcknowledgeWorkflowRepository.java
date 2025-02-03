package com.mct.dms.repositories;

import com.mct.dms.entities.AutomationAcknowledge;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AutomationAcknowledgeWorkflowRepository extends JpaRepository<AutomationAcknowledge,Long> {

    List<AutomationAcknowledge> findByDocument(DocumentEntity document);
    AutomationAcknowledge getByDocumentAndAcknowledger(DocumentEntity document, User acknowledger);

}
