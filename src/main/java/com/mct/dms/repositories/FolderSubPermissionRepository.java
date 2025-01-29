package com.mct.dms.repositories;

import com.mct.dms.entities.FolderSubPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


public interface FolderSubPermissionRepository extends JpaRepository<FolderSubPermission,Long> {
}
