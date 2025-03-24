package com.mct.dms.repositories;


import com.mct.dms.entities.MetadataGroup;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MetadataGroupRepo extends JpaRepository<MetadataGroup,Long> {

    Optional<MetadataGroup> findByGroupName(String groupName);

    @Query("SELECT DISTINCT g FROM MetadataGroup g LEFT JOIN FETCH g.labels")
    List<MetadataGroup> findAllWithLabels();



}