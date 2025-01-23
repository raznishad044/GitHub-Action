package com.mct.dms.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.DocumentFolder;

public interface DocumentFolderRepository extends JpaRepository<DocumentFolder, Long> {

}
