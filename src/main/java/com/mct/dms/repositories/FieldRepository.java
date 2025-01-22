package com.mct.dms.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.Field;

public interface FieldRepository extends JpaRepository<Field, Long> {

    //  List<Field> findByForm(Form form);
}
