package com.mct.dms.repositories;

import com.mct.dms.entities.DocumentLinkEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentLinkRepository  extends JpaRepository<DocumentLinkEntity, Long>  {
    
    List<DocumentLinkEntity> findByDocumentId(Long documentId);

    @Query("SELECT dl FROM DocumentLinkEntity dl WHERE dl.linkedDocument.id = :documentId")
    List<DocumentLinkEntity> findByLinkedDocumentId(@Param("documentId") Long documentId);
}


