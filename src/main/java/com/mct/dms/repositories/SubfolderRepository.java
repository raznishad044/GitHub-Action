package com.mct.dms.repositories;

import com.mct.dms.entities.Subfolder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubfolderRepository extends JpaRepository<Subfolder,Long> {
}
