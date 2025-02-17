package com.mct.dms.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mct.dms.entities.DocCollaboration;

@Repository
public interface DocCollaborationRepository extends JpaRepository<DocCollaboration, Long> {

	@Query(value = "select * from doc_collaboration where document_id = :documentId", nativeQuery = true)
	DocCollaboration findCollabInitiateByDocId(@Param("documentId") Long documentId);


}
