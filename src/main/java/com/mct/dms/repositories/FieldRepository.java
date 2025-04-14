package com.mct.dms.repositories;

import com.mct.dms.entities.Field;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FieldRepository extends JpaRepository<Field, Long> {

    //  List<Field> findByForm(Form form);
}
