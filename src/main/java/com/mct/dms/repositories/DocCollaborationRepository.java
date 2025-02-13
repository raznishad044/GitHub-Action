package com.mct.dms.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mct.dms.entities.DocCollaboration;

@Repository
public interface DocCollaborationRepository extends JpaRepository<DocCollaboration, Long> {

	@Query(value = "select * from doc_collaboration where document_id = :documentId and status = :status", nativeQuery = true)
	List<DocCollaboration> findByDocumentIdAndStatus(@Param("documentId") Long documentId,
			@Param("status") String status);

	@Query(value = "select * from doc_collaboration where status = :status", nativeQuery = true)
	List<DocCollaboration> findByStatus(@Param("status") String status);

}
