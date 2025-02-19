package com.mct.dms.repositories;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.MetadataLabel;
import com.mct.dms.entities.MetadataValue;
import io.lettuce.core.dynamic.annotation.Param;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

public interface MetadataValueRepo extends JpaRepository<MetadataValue,Long> {

    @Query("SELECT mv FROM MetadataValue mv WHERE mv.label.id = :labelId")
    List<MetadataValue> findByLabelId(@Param("labelId") Long labelId);


    @Query("SELECT mv FROM MetadataValue mv " +
            "JOIN FETCH mv.label l " +
            "JOIN FETCH l.type t " +
            "WHERE l.id IN :labelIds")
    List<MetadataValue> findValuesByLabelIds(@Param("labelIds") List<Long> labelIds);

    Optional<MetadataValue> findByLabelAndValue(MetadataLabel label, String valueStr);
    void deleteByDocumentAndLabel(DocumentEntity document, MetadataLabel label);



    @Modifying
    @Transactional
    @Query("DELETE FROM MetadataValue mv WHERE mv.label = :label")
    void deleteByLabel(@Param("label") MetadataLabel label);
}

