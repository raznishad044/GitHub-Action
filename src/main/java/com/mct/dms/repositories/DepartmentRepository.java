package com.mct.dms.repositories;

import java.util.List;
import java.util.Optional;

import com.mct.dms.entities.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mct.dms.entities.Department;
import com.mct.dms.entities.User;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Optional<Department> findByDepartmentName(String departmentName);

    @Modifying
    @Query("UPDATE Department d SET d.departmentHead = NULL WHERE d.id = :departmentId")
    void updateDepartmentHeadToNull(@Param("departmentId") Long departmentId);

    // Update department name to NULL for a given departmentId
    @Modifying
    @Query("UPDATE Department d SET d.departmentName = NULL WHERE d.id = :departmentId")
    void updateDepartmentNameToNull(@Param("departmentId") Long departmentId);

    // Delete department by ID
    void deleteById(Long departmentId);

    List<Department> findByDepartmentHead(User departmentHead);

    @Query("SELECT d FROM DocumentEntity d " +
            "JOIN MetadataValue v ON v.document = d " +
            "JOIN MetadataLabel l ON v.label = l " +
            "WHERE l.labelName = :labelName AND v.value = :value")
    List<DocumentEntity> findByMetadataLabelAndValue(@Param("labelName") String labelName,
                                                     @Param("value") String value);

}
