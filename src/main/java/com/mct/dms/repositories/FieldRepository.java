package com.mct.dms.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.Field;
import com.mct.dms.entities.Form;

public interface FieldRepository extends JpaRepository<Field, Long>{

    List<Field> findByForm(Form form);

}
