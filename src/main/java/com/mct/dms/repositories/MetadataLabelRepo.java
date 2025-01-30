package com.mct.dms.repositories;


import com.mct.dms.entities.MetadataGroup;
import com.mct.dms.entities.MetadataLabel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MetadataLabelRepo extends JpaRepository<MetadataLabel,Long> {

    List<MetadataLabel> findByGroupId(Long groupId);


    Optional<MetadataLabel> findByGroupAndLabelName(MetadataGroup group, String labelName);
}
