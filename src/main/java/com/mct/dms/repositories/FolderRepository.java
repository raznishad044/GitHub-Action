package com.mct.dms.repositories;

import com.mct.dms.entities.Folder;
import com.mct.dms.entities.User;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FolderRepository extends JpaRepository<Folder,Long> {


    Folder findByName(String name);

    @Query("SELECT f FROM Folder f LEFT JOIN FETCH f.documents WHERE f.id = :id")
    Optional<Folder> findByIdWithDocuments(@Param("id") Long id);

    // Corrected method to find folders by document
    @Query("SELECT f FROM Folder f JOIN f.documents d WHERE d.id = :documentId")
    List<Folder> findByDocumentId(@Param("documentId") Long documentId);

    Optional<Folder> findByUserAndName(User user, String myDrive);

    @Query("SELECT f FROM Folder f WHERE f.user.id = :userId AND f.parentFolder IS NULL AND f.archived = false")
    List<Folder> findTopLevelFoldersByUserId(@Param("userId") Long userId);

    List<Folder> findByUserId(Long userId);

    @Query("SELECT f FROM Folder f WHERE f.createdBy = :userEmail AND f.archived = false")
    List<Folder> findAllByCreatedBy(@Param("userEmail") String userEmail);

    boolean existsByNameAndCreatedBy(String name, String createdBy);
    @Modifying
    @Query("UPDATE Folder f SET f.user = NULL WHERE f.user.id = :userId")
    void updateUserIdToNull(@Param("userId") Long userId);


    @Modifying
    @Query("UPDATE Folder f SET f.user = NULL WHERE f.user.id = :userId")
    void updateUserIdToNull(@Param("userId") Long userId);


}
