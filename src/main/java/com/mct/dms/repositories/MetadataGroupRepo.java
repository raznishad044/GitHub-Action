package com.mct.dms.repositories;


import com.mct.dms.entities.MetadataGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MetadataGroupRepo extends JpaRepository<MetadataGroup,Long> {
}
