// package com.mct.dms.repositories;

// import java.util.List;

// import org.springframework.data.jpa.repository.JpaRepository;

// import com.mct.dms.entities.PermissionForDocument;



// public interface PermissionRepo extends JpaRepository<PermissionForDocument, Long> {

//     List<PermissionForDocument> findByDocumentId(Long documentId);

//     PermissionForDocument findByDocumentIdAndUserId(Long documentId, Long userId);

// }