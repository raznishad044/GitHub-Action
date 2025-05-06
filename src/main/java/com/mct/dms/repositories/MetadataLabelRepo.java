package com.mct.dms.repositories;


import com.mct.dms.entities.MetadataGroup;
import com.mct.dms.entities.MetadataLabel;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MetadataLabelRepo extends JpaRepository<MetadataLabel,Long> {


    List<MetadataLabel> findByGroupId(Long groupId);

    Optional<MetadataLabel> findByGroupAndLabelName(MetadataGroup group, String labelName);

    @Query("SELECT l FROM MetadataLabel l " +
            "LEFT JOIN FETCH l.values v " +
            "LEFT JOIN FETCH l.type t " +
            "WHERE l.id IN :labelIds")
    List<MetadataLabel> findLabelsWithValues(@Param("labelIds") List<Long> labelIds);

    @Modifying
    @Transactional
    @Query("DELETE FROM MetadataLabel ml WHERE ml.group = :group")
    void deleteByGroup(@Param("group") MetadataGroup group);

}
