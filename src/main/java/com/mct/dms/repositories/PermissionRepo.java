package com.mct.dms.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.Department;
import com.mct.dms.entities.PermissionForDocument;
import com.mct.dms.entities.User;

public interface PermissionRepo extends JpaRepository<PermissionForDocument, Long> {

    List<PermissionForDocument> findByDocumentId(Long documentId);

    PermissionForDocument findByDocumentIdAndUserId(Long documentId, Long userId);

    List<PermissionForDocument> findByUser(User user);

    List<PermissionForDocument> findByDepartment(Department department);

    List<PermissionForDocument> findByUserId(Long userId);

    boolean existsByUserIdAndDocumentId(Long userId, Long documentId);

   // void deleteAll(List<PermissionForDocument> permissions);
}
