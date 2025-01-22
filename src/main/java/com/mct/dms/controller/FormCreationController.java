package com.mct.dms.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mct.dms.dto.FormDto;
import com.mct.dms.entities.Field;
import com.mct.dms.entities.Form;
import com.mct.dms.entities.SectionEntity;
import com.mct.dms.request.FieldRequest;
import com.mct.dms.request.FormRequest;
import com.mct.dms.request.FormResponseRequest;
import com.mct.dms.request.SectionRequest;
import com.mct.dms.services.FormCreationService;

@RestController
@RequestMapping("/form")
public class FormCreationController {

    @Autowired
    private FormCreationService formService;

    // @PostMapping("/create")
    // public ResponseEntity<FormDto> createForm(@RequestBody FormDto formDto) {
    //     try {
    //         FormDto createdForm = formService.createForm(formDto);
    //         return ResponseEntity.ok(createdForm);
    //     } catch (Exception e) {
    //         return ResponseEntity.badRequest().body(null);
    //     }
    // }
   
    @PostMapping("/create")
    public ResponseEntity<FormDto> createForm(@RequestBody FormRequest formRequest) {
        try {
            // Convert the FormRequest to the required Form and SectionEntity objects
            String formName = formRequest.getFormName();
            List<SectionEntity> sections = formRequest.getSections().stream()
                    .map(this::convertToSectionEntity)
                    .collect(Collectors.toList());

            // Call the service to create the form with sections
            FormDto createdForm = formService.createFormWithSections(formName, sections);

            // Return the created FormDto
            return ResponseEntity.ok(createdForm);
        } catch (Exception e) {
            // Log and return error response
            e.printStackTrace();
            return ResponseEntity.status(500).body(null);
        }
    }


    private SectionEntity convertToSectionEntity(SectionRequest sectionRequest) {
        SectionEntity sectionEntity = new SectionEntity();
        sectionEntity.setTitle(sectionRequest.getTitle());
        sectionEntity.setHeading(sectionRequest.getHeading());
        sectionEntity.setDescription(sectionRequest.getDescription());
        List<Field> fields = sectionRequest.getFields().stream()
                .map(this::convertToFieldEntity)
                .collect(Collectors.toList());
        fields.forEach(field -> field.setSection(sectionEntity)); // Link fields to the section
        sectionEntity.setFields(fields);
        return sectionEntity;
    }

    private Field convertToFieldEntity(FieldRequest fieldRequest) {
        Field field = new Field();
       // field.setDescription(fieldRequest.getDescription());
      //  field.setSubtitle(fieldRequest.getSubtitle());
        field.setQuestion(fieldRequest.getQuestion());
        field.setType(fieldRequest.getType());
        field.setOptions(fieldRequest.getOptions());
        return field;
    }

    @PostMapping("/submit")
    public ResponseEntity<String> submitForm(@RequestBody FormResponseRequest formResponseRequest) {
        try {
            // Fetch the form entity using the form ID
            Form form = formService.getFormById(formResponseRequest.getFormId());

            // Get the logged-in user's email
            String userEmail = getLoggedInUserEmail();

            // Save the form response
            formService.saveUserAnswers(form, formResponseRequest.getResponses(), userEmail);

            // Return a success message
            return ResponseEntity.ok("Form response saved successfully");
        } catch (Exception e) {
            // Log the exception
            e.printStackTrace();
            // Return a 500 Internal Server Error response
            return ResponseEntity.status(500).body("Error saving form response");
        }
    }

    private String getLoggedInUserEmail() {
        // Implement logic to get the logged-in user's email
        // This might involve fetching the user details from the security context or session
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

}
