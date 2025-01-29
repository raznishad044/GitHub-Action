package com.mct.dms.repositories;

import com.mct.dms.entities.Folder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FolderRepository extends JpaRepository<Folder,Long> {
    Folder findByName(String folderName);
}
