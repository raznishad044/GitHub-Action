package com.mct.dms.repositories;

import com.mct.dms.entities.ArchiveEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArchiveRepository extends JpaRepository<ArchiveEntity,Long> {

    List<ArchiveEntity> findByParentFolderIdOrId(Long folderId, Long folderId2);

    List<ArchiveEntity> findByParentFolderId(Long id);


}
