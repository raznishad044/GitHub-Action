package com.mct.dms.repositories;

import com.mct.dms.entities.Approval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalRepository extends JpaRepository<Approval, Long>{

      // Find all approvals for a specific document
      List<Approval> findByDocumentId(Long documentId);

      // Fetch a specific approval by document ID and approver ID
      List<Approval> findByDocumentIdAndApproverId(Long documentId, Long approverId);

}
