package com.mct.dms.repositories;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.RequestBody;

import com.mct.dms.dto.DocumentSearchDto;
import com.mct.dms.entities.AutomationWorkflowTemplate;
import com.mct.dms.entities.Department;
import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.Folder;
import com.mct.dms.entities.User;

public interface DocumentRepository extends JpaRepository<DocumentEntity, Long> {

    // Method to check if a file exists by its name
    boolean existsByFileName(String fileName);

    // Method to find a file by its name
    Optional<DocumentEntity> findByFileName(String fileName);

    List<DocumentEntity> findByKeyword(String keyword);

    // List<DocumentEntity> findByDepartment_Name(String departmentName);
    List<DocumentEntity> findByAssignToOwner(User user);

    List<DocumentEntity> findByAssignToDepartments(Department department);

    @Query("SELECT d.fileName FROM DocumentEntity d WHERE d.id = :id")
    String findFileNameById(Long id);

    @Query("SELECT new com.mct.dms.dto.DocumentSearchDto(f.id, f.fileName, f.createdBy, f.createdDate, f.version) " +
            "FROM DocumentEntity f " +
            "WHERE LOWER(f.fileName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
            "AND f.createdBy = :createdBy " +
            "AND f.archived = false ")  // Excludes archived documents)
    List<DocumentSearchDto> searchFilesByNameAndUser(
            @Param("searchTerm") String searchTerm,
            @Param("createdBy") String createdBy);

    @Query("SELECT new com.mct.dms.dto.DocumentSearchDto(d.id, d.fileName, d.createdBy, d.createdDate, d.version) " +
            "FROM DocumentEntity d " +
            "WHERE LOWER(d.keyword) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "AND d.createdBy = :createdBy " +
            "AND d.archived = false ") // Excludes archived documents
    List<DocumentSearchDto> findByKeywordContainingIgnoreCase(
            @Param("keyword") String keyword,
            @Param("createdBy") String createdBy);


    @Query("SELECT new com.mct.dms.dto.DocumentSearchDto(d.id, d.fileName, d.createdBy, d.createdDate, d.version) " +
            "FROM DocumentEntity d " +
            "WHERE d.version = :version " +
            "AND d.createdBy = :createdBy " +
            "AND d.archived = false ") // Excludes archived documents)
    List<DocumentSearchDto> findByVersion(
            @Param("version") BigDecimal version,
            @Param("createdBy") String createdBy);


    @Query("SELECT new com.mct.dms.dto.DocumentSearchDto(d.id, d.fileName, d.createdBy, d.createdDate, d.version) " +
            "FROM DocumentEntity d " +
            "WHERE d.createdDate BETWEEN :startDate AND :endDate " +
            "AND d.createdBy = :createdBy " +
            "AND d.archived = false ") // Excludes archived documents)
    List<DocumentSearchDto> findDocumentsByCreatedDateBetween(
            @Param("startDate") Date startDate,
            @Param("endDate") Date endDate,
            @Param("createdBy") String createdBy);

    @Query("SELECT DISTINCT mv.document FROM MetadataValue mv " +
            "JOIN mv.label l " +
            "JOIN l.group g " +
            "WHERE g.groupName = :groupName " +
            "AND l.labelName = :labelName " +
            "AND mv.value = :value")
    List<DocumentEntity> findDocumentsByMetadata(@RequestBody String groupName, String labelName, String value);

    //  Collection<? extends DocumentEntity> findByFolderId(Long folderId);

    Collection<? extends DocumentEntity> findByFolderPath(String path);

    Collection<? extends DocumentEntity> findByFolder(Folder folder);

    @Query("SELECT d FROM DocumentEntity d " +
            "JOIN MetadataValue v ON v.document = d " +
            "JOIN MetadataLabel l ON v.label = l " +
            "WHERE l.labelName = :labelName AND v.value = :value")
    List<DocumentEntity> findByMetadataLabelAndValue(@Param("labelName") String labelName, @Param("value") String value);


    List<DocumentEntity> findByFolderId(Long folderId);

    @Query("SELECT d FROM DocumentEntity d WHERE d.archived = false")
    List<DocumentEntity> findAllActiveDocuments();

    @Query("SELECT d FROM DocumentEntity d WHERE d.keyword = :keyword AND d.archived = false")
    List<DocumentEntity> findActiveDocumentsByKeyword(@Param("keyword") String keyword);

    Optional<DocumentEntity> findByIdAndFolderId(Long documentId, Long folderId);

//    Optional<DocumentEntity> findByNameAndFolderPath(String name, String folderPath);

    boolean existsByFileNameAndFilePathAndCreatedBy(String fileName, String filePath, String createdBy);

    List<DocumentEntity> findByWorkflowTemplate(AutomationWorkflowTemplate workflowTemplate);

    @Query("SELECT d FROM DocumentEntity d WHERE d.createdBy = :email AND d.archived = false")
    List<DocumentEntity> findByCreatedBy(String email);

    @Query("SELECT d FROM DocumentEntity d WHERE d.archived = true AND d.createdBy = :createdBy")
    List<DocumentEntity> findArchivedDocumentsByCreatedBy(@Param("createdBy") String createdBy);


    @Query("SELECT d.filePath FROM DocumentEntity d WHERE d.id = :id")
    String findPathById(@Param("id") Long documentId);

    @Query("SELECT COUNT(d) FROM DocumentEntity d JOIN d.assignToDepartments dept WHERE dept.id = :departmentId")
    long countDocumentsByDepartmentId(@Param("departmentId") Long departmentId);


    @Query("SELECT d FROM DocumentEntity d " +
       "LEFT JOIN d.assignToDepartments dep " +
       "LEFT JOIN PermissionForDocument pfd ON pfd.document = d " +
       "WHERE d.createdBy = :userEmail " + // Now using email instead of username
       "   OR d.assignToOwner = :user " +
       "   OR dep IN :departments " +
       "   OR pfd.user = :user")
List<DocumentEntity> findDocumentsForUser(@Param("userEmail") String userEmail, 
                                          @Param("user") User user,
                                          @Param("departments") List<Department> departments);

                                      //    List<DocumentEntity> findByCreatedBy(String createdBy);
                                      @Query("SELECT d FROM DocumentEntity d WHERE d.id IN :ids AND d.archived = false")
                                      List<DocumentEntity> findActiveDocuments(@Param("ids") List<Long> ids);


    boolean existsByFileNameAndCreatedBy(String fileName,  String createdBy);

    @Query("SELECT d FROM DocumentEntity d WHERE d.originalDocument.id = :originalId ORDER BY d.id DESC LIMIT 1")
    DocumentEntity findLatestSignedDocument(@Param("originalId") Long originalDocumentId);


    Optional<DocumentEntity> findByFilePath(String string);

    @Modifying
    @Query("UPDATE DocumentEntity d SET d.user = null WHERE d.user.id = :userId")
    void nullifyUserInDocuments(@Param("userId") Long userId);

    boolean existsByWorkflowTemplateId(Long templateId);



}

