package com.mct.dms.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mct.dms.dto.*;
import com.mct.dms.entities.*;
import com.mct.dms.services.FormService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mct.dms.dto.FieldDto;
import com.mct.dms.dto.FormDto;
import com.mct.dms.dto.FormResponseDto;
import com.mct.dms.dto.ImageDto;
import com.mct.dms.dto.SectionDto;
import com.mct.dms.dto.TableEntityDto;
import com.mct.dms.dto.TableQuestionDto;
import com.mct.dms.entities.Field;
import com.mct.dms.entities.Form;
import com.mct.dms.entities.Image;
import com.mct.dms.entities.SectionEntity;
import com.mct.dms.entities.TableEntity;
import com.mct.dms.entities.TableQuestion;
import com.mct.dms.services.FormService;

@RestController
@RequestMapping("/form")
public class FormController {


    private static final Logger logger = LoggerFactory.getLogger(FormController.class);
    @Autowired
    private FormService formService;


    @Autowired
    private ObjectMapper objectMapper;

    @PostMapping("/create")
    public ResponseEntity<FormDto> createDynamicForm(
            @RequestParam String formName,
            @RequestParam String description,
            @RequestParam("sections") String sectionsJson,
            @RequestParam(value = "images", required = false) List<MultipartFile> images,
            @RequestParam String digitalSignatureText) {

        // Deserialize sections JSON to List<SectionEntity>
        List<SectionEntity> sections = parseSectionsJson(sectionsJson);

        FormDto formDto = formService.createDynamicForm(formName,description, sections, images,digitalSignatureText);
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

    @GetMapping("/form/{formId}")
    public ResponseEntity<FormDto> getFormId(@PathVariable Long formId) {
        Form form = formService.getFormById(formId);
        FormDto formDto = toFormDto(form); // Convert Form to FormDto
        return ResponseEntity.ok(formDto);
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<FormDto>> getAll() {
        List<Form> forms = formService.getAll();
        if (forms == null || forms.isEmpty()) {
            return ResponseEntity.ok(Collections.emptyList());
        }

        List<FormDto> formDtos = forms.stream()
                .filter(Objects::nonNull) // Filter out null entries
                .map(this::toFormDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(formDtos);
    }

    private FormDto toFormDto(Form form) {
        FormDto formDto = new FormDto();
        formDto.setId(form.getId());
        formDto.setFormName(form.getFormName());
        formDto.setUuid(form.getUuid());
        formDto.setFormLink(form.getFormLink());
        formDto.setDescription(form.getDescription());
        // Decode the Base64-encoded digital signature
    //   byte[] decodedSignature = Base64.getDecoder().decode(form.getDigitalSignature());
       formDto.setDigitalSignature(form.getDigitalSignature());
        formDto.setSignedContent(form.getSignedContent());
        formDto.setSections(form.getSections().stream()
                .map(this::toSectionDto)
                .collect(Collectors.toList()));
        return formDto;
    }

    private SectionDto toSectionDto(SectionEntity section) {
        SectionDto sectionDto = new SectionDto();
        sectionDto.setId(section.getId());
        sectionDto.setTitle(section.getTitle());
        sectionDto.setHeading(section.getHeading());
        sectionDto.setDescription(section.getDescription());
        sectionDto.setFields(section.getFields().stream()
                .map(this::toFieldDto)
                .collect(Collectors.toList()));
        sectionDto.setImages(section.getImages().stream()
                .map(this::toImageDto)
                .collect(Collectors.toList()));
        sectionDto.setTableEntities(section.getTableEntities().stream()
                .map(this::toTableEntityDto)
                .collect(Collectors.toList()));

        // Log the fields and options
        section.getFields().forEach(field -> {
            System.out.println("Field: " + field.getQuestion());
            System.out.println("Options: " + field.getOptions());
        });
        return sectionDto;
    }

    private FieldDto toFieldDto(Field field) {
        FieldDto fieldDto = new FieldDto();
        fieldDto.setId(field.getId());
        fieldDto.setQuestion(field.getQuestion());
        fieldDto.setType(field.getType());
        fieldDto.setOptions(field.getOptions()); // Assuming options is a field in Field
        return fieldDto;
    }

    private ImageDto toImageDto(Image image) {
        ImageDto imageDto = new ImageDto();
        imageDto.setId(image.getId());
        imageDto.setImageKey(image.getImageKey());
        imageDto.setImageTitle(image.getImageTitle());
        imageDto.setOriginalFileName(image.getOriginalFileName());
//         imageDto.setFilePath(image.getFilePath());
        if (image.getFilePath() != null && !image.getFilePath().isEmpty()) {
            try {
                byte[] imageBytes = Files.readAllBytes(Paths.get(image.getFilePath()));
                imageDto.setImageBytes(imageBytes); // Set image as byte array
            } catch (IOException e) {
                e.printStackTrace();
                imageDto.setImageBytes(null);
            }
        }
        return imageDto;
    }


    private TableEntityDto toTableEntityDto(TableEntity tableEntity) {
        TableEntityDto tableEntityDto = new TableEntityDto();
        tableEntityDto.setId(tableEntity.getId());
        tableEntityDto.setTableName(tableEntity.getTableName());
        tableEntityDto.setTableTitle(tableEntity.getTableTitle());
        tableEntityDto.setTableQuestions(tableEntity.getTableQuestions().stream()
                .map(this::toTableQuestionDto)
                .collect(Collectors.toList()));
        return tableEntityDto;
    }

    private TableQuestionDto toTableQuestionDto(TableQuestion tableQuestion) {
        TableQuestionDto tableQuestionDto = new TableQuestionDto();
        tableQuestionDto.setId(tableQuestion.getId());
        tableQuestionDto.setQuestions(tableQuestion.getQuestions());
        return tableQuestionDto;
    }

    private String convertImageToBase64(String imagePath) {
        try {
            byte[] imageBytes = Files.readAllBytes(Paths.get(imagePath));
            return "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(imageBytes);
        } catch (Exception e) {
            return null; // Handle errors properly in production
        }
    }


    @PostMapping("/{formId}/responses")
    public ResponseEntity<String> saveFormResponses(
            @PathVariable Long formId,
            @RequestBody FormResponseRequest formResponseRequest) {

        try {
            String userEmail = formService.getLoggedInUserEmail();
            formService.saveFormResponses(formId, formResponseRequest.getFieldAnswers(), formResponseRequest.getTableAnswers(), userEmail);
            return ResponseEntity.ok("Form responses saved successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("An error occurred while saving form responses.");
        }
    }

    public static class FormResponseRequest {
        private Map<String, String> fieldAnswers;
        private Map<String, Map<String, String>> tableAnswers;

        public Map<String, String> getFieldAnswers() {
            return fieldAnswers;
        }

        public void setFieldAnswers(Map<String, String> fieldAnswers) {
            this.fieldAnswers = fieldAnswers;
        }

        public Map<String, Map<String, String>> getTableAnswers() {
            return tableAnswers;
        }

        public void setTableAnswers(Map<String, Map<String, String>> tableAnswers) {
            this.tableAnswers = tableAnswers;
        }
    }


    @GetMapping("/{uuid}")
    public ResponseEntity<FormDto> getFormUuid(@PathVariable String uuid) {
        Form form = formService.getFormByUuid(uuid);
        FormDto formDto = toFormDto(form); // Convert Form to FormDto
        return ResponseEntity.ok(formDto);

    }


    @GetMapping("/{formId}/columns-with-responses")
    public ResponseEntity<FormResponseDto> getFormColumnsWithResponses(@PathVariable Long formId) {
        try {
            Map<String, Object> result = formService.getFormColumnsWithResponses(formId);
            FormResponseDto responseDto = toFormResponseDto(result);
            return ResponseEntity.ok(responseDto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    private FormResponseDto toFormResponseDto(Map<String, Object> result) {
        FormResponseDto responseDto = new FormResponseDto();
        responseDto.setFormName((String) result.get("formName"));
        responseDto.setColumns((List<String>) result.get("columns"));
        responseDto.setResponses((List<Map<String, Object>>) result.get("responses"));
        responseDto.setSectionResponses((Map<String, List<Map<String, Object>>>) result.get("sectionResponses"));
        return responseDto;
    }


    @DeleteMapping("/{formId}")
    public ResponseEntity<String> deleteForm(@PathVariable Long formId) {
        try {
            formService.deleteForm(formId);
            return ResponseEntity.ok("Form and related data deleted successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("An error occurred while deleting the form.");
        }
    }


    @GetMapping("/user")
    public ResponseEntity<List<FormDto>> getFormsByCreatedBy(@RequestParam String createdBy) {
        List<FormDto> forms = formService.getFormsByCreatedBy(createdBy);
        return ResponseEntity.ok(forms);
    }
}


