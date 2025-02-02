package com.mct.dms.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.mct.dms.entities.Folder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mct.dms.dto.DocumentSearchDto;
import com.mct.dms.entities.Department;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.User;
import org.springframework.web.bind.annotation.RequestBody;

public interface DocumentRepository extends JpaRepository<DocumentEntity, Long> {

    // Method to check if a file exists by its name
    boolean existsByFileName(String fileName);

    // Method to find a file by its name
    Optional<DocumentEntity> findByFileName(String fileName);

    List<DocumentEntity> findByKeyword(String keyword);

    //  List<DocumentEntity> findByDepartment_Name(String departmentName);
//   @Query("SELECT f FROM DocumentEntity f WHERE " +
//   "LOWER(f.fileName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
//   "LOWER(ELEMENT(f.assignToDepartments).name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +  // Use ELEMENT to access the name of the Department
//   "LOWER(f.createdBy) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
//   "LOWER(f.assignToOwner.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +  // Assuming User has a username field
//   "LOWER(f.keyword) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
//   "LOWER(f.comment) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
//   "LOWER(f.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
//   "LOWER(f.notifyUsers) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
// List<DocumentEntity> searchFiles(@Param("searchTerm") String searchTerm);
// @Query("SELECT f FROM DocumentEntity f " +
//        "LEFT JOIN f.assignToDepartments d " + // JOIN with departments
//        "LEFT JOIN f.assignToOwner u " + // JOIN with assignToOwner (User entity)
//        "WHERE LOWER(f.fileName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
//        "LOWER(f.createdBy) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
//        "LOWER(u.fullName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " + // User's username
//        "LOWER(f.keyword) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
//        "LOWER(f.comment) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
//        "LOWER(f.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) "
//     //   "LOWER(f.notifyUserIds) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
//     //   "LOWER(d.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
//        ) // Department's name
// List<DocumentEntity> searchFiles(@Param("searchTerm") String searchTerm);
// @Query("SELECT f.fileName FROM DocumentEntity f WHERE LOWER(f.fileName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
// List<String> searchFilesByName(@Param("searchTerm") String searchTerm);
    @Query("SELECT new com.mct.dms.dto.DocumentSearchDto(f.fileName, f.createdBy, f.createdDate, f.version) "
            + "FROM DocumentEntity f WHERE LOWER(f.fileName) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<DocumentSearchDto> searchFilesByName(@Param("searchTerm") String searchTerm);

    // Custom query to fetch only the file name by document ID
    @Query("SELECT d.fileName FROM DocumentEntity d WHERE d.id = :id")
    String findFileNameById(Long id);

    List<DocumentEntity> findByAssignToOwner(User user);

    List<DocumentEntity> findByAssignToDepartments(Department department);


    @Query("SELECT DISTINCT mv.document FROM MetadataValue mv " +
            "JOIN mv.label l " +
            "JOIN l.group g " +
            "WHERE g.groupName = :groupName " +
            "AND l.labelName = :labelName " +
            "AND mv.value = :value")
    List<DocumentEntity> findDocumentsByMetadata( @RequestBody String groupName,String labelName,String value);

    Collection<? extends DocumentEntity> findByFolderId(Long folderId);

    Collection<? extends DocumentEntity> findByFolderPath(String path);

    Collection<? extends DocumentEntity> findByFolder(Folder folder);

    @Query("SELECT d FROM DocumentEntity d " +
            "JOIN MetadataValue v ON v.document = d " +
            "JOIN MetadataLabel l ON v.label = l " +
            "WHERE l.labelName = :labelName AND v.value = :value")
    List<DocumentEntity> findByMetadataLabelAndValue(@Param("labelName") String labelName,
                                                     @Param("value") String value);
}


