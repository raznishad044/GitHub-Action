package com.mct.dms.repositories;

import com.mct.dms.entities.Approval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApprovalRepository extends JpaRepository<Approval, Long>{

      // Find all approvals for a specific document
      List<Approval> findByDocumentId(Long documentId);

      // Fetch a specific approval by document ID and approver ID
      Optional<Approval> findByDocumentIdAndApproverId(Long documentId, Long approverId);

}
