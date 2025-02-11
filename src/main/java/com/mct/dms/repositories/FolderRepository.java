package com.mct.dms.repositories;

import com.mct.dms.entities.Folder;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FolderRepository extends JpaRepository<Folder,Long> {


    Optional<Folder> findByName(String name);

    @Query("SELECT f FROM Folder f LEFT JOIN FETCH f.documents WHERE f.id = :id")
    Optional<Folder> findByIdWithDocuments(@Param("id") Long id);
}
