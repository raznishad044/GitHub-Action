package com.mct.dms.repositories;

import com.mct.dms.entities.DocumentEditHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentEditHistoryRepository extends JpaRepository<DocumentEditHistory,Long> {

    List<DocumentEditHistory> findByDocumentId(Long documentId);

    Optional<DocumentEditHistory> findTopByDocumentIdOrderByVersionHistoryDesc(Long documentId);

  //  Optional<DocumentEditHistory> findTopByDocument_DocumentIdOrderByVersionHistoryDesc(Long documentId);

    Optional<DocumentEditHistory> findTopByDocument_IdOrderByVersionHistoryDesc(Long id);

}
