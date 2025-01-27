package com.mct.dms.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.dto.FormDto;
import com.mct.dms.entities.Field;
import com.mct.dms.entities.Form;
import com.mct.dms.entities.Image;
import com.mct.dms.entities.SectionEntity;
import com.mct.dms.request.FieldRequest;
import com.mct.dms.request.FormRequest;
import com.mct.dms.request.FormResponseRequest;
import com.mct.dms.request.ImageRequest;
import com.mct.dms.request.SectionRequest;
import com.mct.dms.services.FormCreationService;

@RestController
@RequestMapping("/form")
public class FormCreationController {

    @Autowired
    private FormCreationService formService;

   
    // @PostMapping("/create1")
    // public ResponseEntity<FormDto> createForm(@RequestBody FormRequest formRequest) {
    //     try {
    //         // Convert the FormRequest to the required Form and SectionEntity objects
    //         String formName = formRequest.getFormName();
    //         List<SectionEntity> sections = formRequest.getSections().stream()
    //                 .map(this::convertToSectionEntity)
    //                 .collect(Collectors.toList());

    //         // Call the service to create the form with sections
    //         FormDto createdForm = formService.createFormWithSections(formName, sections);

    //         // Return the created FormDto
    //         return ResponseEntity.ok(createdForm);
    //     } catch (Exception e) {
    //         // Log and return error response
    //         e.printStackTrace();
    //         return ResponseEntity.status(500).body(null);
    //     }
    // }
    
     @PostMapping("/create")
    public ResponseEntity<FormDto> createFormWithSections(
            @RequestParam String formName,
            @RequestBody List<SectionEntity> sections) {
        FormDto createdForm = formService.createFormWithSections(formName, sections);
        return ResponseEntity.ok(createdForm);
    }

    // @PostMapping("/create23")
    // public FormDto createFormWithImages(@RequestParam String formName, 
    //                                     @RequestParam(value = "sections") List<String> sectionsJson,
    //                                     @RequestParam(value = "images", required = false) List<MultipartFile> images) {
    //     return formService.createFormWithSections(formName, sectionsJson, images);
    // }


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

        if (sectionRequest.getImages() != null) {
            List<Image> images = sectionRequest.getImages().stream()
                    .map(this::convertToImageEntity)
                    .collect(Collectors.toList());
            images.forEach(image -> image.setSection(sectionEntity));
            sectionEntity.setImages(images);
        }
        return sectionEntity;
    }
    private Image convertToImageEntity(ImageRequest imageRequest) {
    Image image = new Image();
    image.setImageKey(imageRequest.getImageKey());
    image.setImageTitle(imageRequest.getImageTitle());
    return image;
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

     @PostMapping("/{formId}/answers")
    public ResponseEntity<String> saveUserAnswers(
            @PathVariable Long formId,
            @RequestBody Map<String, String> answers) {
        Form form = formService.getFormById(formId);
        String userEmail = formService.getLoggedInUserEmail();
        formService.saveUserAnswers(form, answers, userEmail);
        return ResponseEntity.ok("Answers saved successfully!");
    }

    private String getLoggedInUserEmail() {
        // Implement logic to get the logged-in user's email
        // This might involve fetching the user details from the security context or session
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    @GetMapping("/{formId}")
    public ResponseEntity<FormDto> getFormById(@PathVariable Long formId) {
        Form form = formService.getFormById(formId);
        FormDto formDto = new FormDto();
        formDto.setId(form.getId());
        formDto.setFormName(form.getFormName());
        // Add more logic if necessary to convert to FormDto
        return ResponseEntity.ok(formDto);
    }

}
