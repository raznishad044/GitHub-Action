package com.mct.dms.repositories;

import com.mct.dms.entities.Department;
import com.mct.dms.entities.PermissionForDocument;
import com.mct.dms.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PermissionRepo extends JpaRepository<PermissionForDocument, Long> {

    List<PermissionForDocument> findByDocumentId(Long documentId);

    PermissionForDocument findByDocumentIdAndUserId(Long documentId, Long userId);

    List<PermissionForDocument> findByUser(User user);

    List<PermissionForDocument> findByDepartment(Department department);

    List<PermissionForDocument> findByUserId(Long userId);

    boolean existsByUserIdAndDocumentId(Long userId, Long documentId);

   // void deleteAll(List<PermissionForDocument> permissions);
}
