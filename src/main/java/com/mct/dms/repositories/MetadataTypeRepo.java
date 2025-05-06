package com.mct.dms.repositories;


import com.mct.dms.entities.MetadataLabel;
import com.mct.dms.entities.MetadataType;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MetadataTypeRepo extends JpaRepository<MetadataType, Long> {

    @Modifying
    @Transactional
    @Query("DELETE FROM MetadataType mt WHERE mt.label = :label")
    void deleteByLabel(@Param("label") MetadataLabel label);

}
