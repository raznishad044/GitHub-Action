package com.mct.dms.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mct.dms.entities.Form;

public interface FormRepository extends JpaRepository<Form, String> {

    //  Form findByTitle(String title);

    Optional<Form> findByFormName(String formName);

    Form getFormById(Long  formId);

    Form getFormByFormName(String formName);

    // Add this method to find a form by UUID
    Form findByUuid(String uuid);
}
