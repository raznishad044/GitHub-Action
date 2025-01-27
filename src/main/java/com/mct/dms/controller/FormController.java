package com.mct.dms.controller;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mct.dms.entities.Form;
import com.mct.dms.request.FormSendingRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.dto.FormDto;
import com.mct.dms.entities.SectionEntity;
import com.mct.dms.services.FormService;

@RestController
@RequestMapping("/forms")
public class FormController {

    @Autowired
    private FormService formService;


    @PostMapping("/create")
    public ResponseEntity<FormDto> createDynamicForm(
            @RequestParam String formName,
            @RequestParam("sections") String sectionsJson,
            @RequestParam("images") List<MultipartFile> images) {

        // Deserialize sections JSON to List<SectionEntity>
        List<SectionEntity> sections = parseSectionsJson(sectionsJson);

        FormDto formDto = formService.createDynamicForm(formName, sections, images);
        return ResponseEntity.ok(formDto);
    }



    private List<SectionEntity> parseSectionsJson(String sectionsJson) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(sectionsJson, new TypeReference<List<SectionEntity>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse sections JSON", e);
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

    // Endpoint to get a form by its name
    @GetMapping("/{formId}")
    public ResponseEntity<Form> getFormById(@PathVariable Long formId) {
        Form form = formService.getFormById(formId);
        FormDto formDto = new FormDto();
        formDto.setId(form.getId());
        formDto.setFormName(form.getFormName());
        // Add more logic if necessary to convert to FormDto
        return ResponseEntity.ok(form);
    }

}
    