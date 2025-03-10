package com.mct.dms.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.mct.dms.entities.DocCollaborationAudit;

@Repository
public interface DocCollaborationAuditRepository extends JpaRepository<DocCollaborationAudit, Long> {

	@Query(value = "select * from doc_collaboration_audit where doc_collaboration_id = :docCollaborationId", nativeQuery = true)
	List<DocCollaborationAudit> findByInitiateId(@Param("docCollaborationId") Long docCollaborationId); //

	@Query(value = "select * from doc_collaboration_audit where document_id = :documentId", nativeQuery = true)
	List<DocCollaborationAudit> findByDocumentId(@Param("documentId") Long documentId);

	@Modifying
	@Transactional
	@Query(value = "UPDATE doc_collaboration_audit SET status='INACTIVE', action = 'COMPLETE'  WHERE collaborator_id = :collaboratorId AND doc_collaboration_id = :docCollaborationId", nativeQuery = true)
	void updateRejectActionInCollabAudit(@Param("collaboratorId") Long collaboratorId,
			@Param("docCollaborationId") Long docCollaborationId);

	@Modifying
	@Transactional
	@Query(value = "UPDATE doc_collaboration_audit SET status='INACTIVE', action='COMPLETE' WHERE doc_collaboration_id = :docCollaborationId", nativeQuery = true)
	void updateCompleteActionInCollabAudit(Long docCollaborationId);

	@Modifying
	@Transactional
	@Query(value = "UPDATE doc_collaboration_audit SET updated_by = :updatedBy "
			+ "WHERE doc_collaboration_id = :docCollaborationId AND id = "
			+ "(SELECT id FROM (SELECT id FROM doc_collaboration_audit "
			+ "WHERE doc_collaboration_id = :docCollaborationId " + "ORDER BY id DESC "
			+ "LIMIT 1 OFFSET 1) subquery)", nativeQuery = true)
	void workflowUpdatedByInCollabAudit(@Param("updatedBy") String updatedBy,
			@Param("docCollaborationId") Long docCollaborationId);

}
