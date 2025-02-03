package com.mct.dms.repositories;

import com.mct.dms.entities.TableEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TableEntityRepository extends JpaRepository<TableEntity,Long> {
}
