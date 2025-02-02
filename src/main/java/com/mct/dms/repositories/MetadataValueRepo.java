package com.mct.dms.repositories;

import com.mct.dms.entities.DocumentEntity;
import com.mct.dms.entities.MetadataLabel;
import com.mct.dms.entities.MetadataValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Optional;

public interface MetadataValueRepo extends JpaRepository<MetadataValue,Long> {

    List<MetadataValue> findByLabelId(Long labelId);

    @Query("SELECT mv FROM MetadataValue mv " +
            "JOIN mv.label l " +
            "JOIN l.group g " +
            "WHERE mv.value = :value " +
            "AND l.labelName = :labelName " +
            "AND g.groupName = :groupName")
    List<MetadataValue> findByGroupAndLabelAndValue(@RequestBody String groupName, String labelName, String value);

    Optional<MetadataValue> findByLabelAndValue(MetadataLabel label, String valueStr);
    void deleteByDocumentAndLabel(DocumentEntity document, MetadataLabel label);
}
