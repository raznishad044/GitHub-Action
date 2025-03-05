package com.mct.dms.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.mct.dms.entities.DocumentLinkEntity;

import io.lettuce.core.dynamic.annotation.Param;

@Repository
public interface DocumentLinkRepository  extends JpaRepository<DocumentLinkEntity, Long>  {
    
    List<DocumentLinkEntity> findByDocumentId(Long documentId);

    @Query("SELECT dl FROM DocumentLinkEntity dl WHERE dl.linkedDocument.id = :documentId")
    List<DocumentLinkEntity> findByLinkedDocumentId(@Param("documentId") Long documentId);
}


