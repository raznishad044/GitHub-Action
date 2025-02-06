package com.mct.dms.repositories;

import com.mct.dms.entities.Folder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FolderRepository extends JpaRepository<Folder,Long> {


    Optional<Folder> findByName(String name);
}
