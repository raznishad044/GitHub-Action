package com.mct.dms.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mct.dms.entities.DocumentEntity;

public interface DocumentRepository extends JpaRepository<DocumentEntity, Long>{

     // Method to check if a file exists by its name
    boolean existsByFileName(String fileName);

    // Method to find a file by its name
    Optional<DocumentEntity> findByFileName(String fileName);

    List<DocumentEntity> findByKeyword(String keyword);

    List<DocumentEntity> findByAssignToDepartment(String assignToDepartment);

    @Query("SELECT f FROM DocumentEntity f WHERE " +
            "LOWER(f.fileName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(f.assignToDepartment) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(f.createdBy) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(f.assignToOwner) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(f.keyword) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(f.comment) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(f.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(f.notifyUsers) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<DocumentEntity> searchFiles(@Param("searchTerm") String searchTerm);

    // Custom query to fetch only the file name by document ID
    @Query("SELECT d.fileName FROM DocumentEntity d WHERE d.id = :id")
    String findFileNameById(Long id);

}
