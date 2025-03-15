package com.mct.dms.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.Form;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FormRepository extends JpaRepository<Form, Long> {

    //  Form findByTitle(String title);

    Optional<Form> findByFormName(String formName);

    Optional<Form> findByFormNameAndCreatedBy(String formName, String createdBy);

    Form getFormById(Long  formId);

    Form getFormByFormName(String formName);

    // Add this method to find a form by UUID
    Form findByUuid(String uuid);


    @Query("SELECT f FROM Form f WHERE f.createdBy = :createdBy")
    List<Form> findFormsByCreatedBy(@Param("createdBy") String createdBy);
}
