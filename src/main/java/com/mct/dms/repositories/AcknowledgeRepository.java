package com.mct.dms.repositories;

import com.mct.dms.entities.Acknowledge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AcknowledgeRepository extends JpaRepository<Acknowledge, Long>{

    // Find all approvals for a specific document
    List<Acknowledge> findByDocumentId(Long documentId);

    // Fetch a specific approval by document ID and acknowledger ID
    List<Acknowledge> findByDocumentIdAndAcknowledgerId(Long documentId, Long acknowledgerId);
    

}