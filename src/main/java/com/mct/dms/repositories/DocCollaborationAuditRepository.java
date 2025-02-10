package com.mct.dms.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mct.dms.entities.DocCollaboration;
import com.mct.dms.entities.DocCollaborationAudit;

@Repository
public interface DocCollaborationAuditRepository extends JpaRepository<DocCollaborationAudit, Long> {

	@Query(value = "select * from doc_collaboration_audit where doc_collaboration_id = :docCollaborationId", nativeQuery = true)
	List<DocCollaborationAudit> findByInitiateId(@Param("docCollaborationId") Long docCollaborationId); // 

	
	@Query(value = "select * from doc_collaboration_audit order by id desc limit 1,1", nativeQuery = true)
	DocCollaborationAudit findSecondLastRecordById();
	
	
	// USE
	@Query(value = "select * from doc_collaboration_audit where document_id = :documentId and status = :status", nativeQuery = true)
	List<DocCollaborationAudit> findByDocumentIdAndStatus(@Param("documentId") Long documentId, @Param("status") String status);
}
