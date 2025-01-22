package com.mct.dms.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.Form;

public interface FormRepository extends JpaRepository<Form, Long> {

    //  Form findByTitle(String title);
}
