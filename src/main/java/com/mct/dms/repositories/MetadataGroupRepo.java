package com.mct.dms.repositories;


import com.mct.dms.entities.MetadataGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MetadataGroupRepo extends JpaRepository<MetadataGroup,Long> {
    Optional<MetadataGroup> findByGroupName(String groupName);

}
