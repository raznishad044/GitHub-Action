// package com.mct.dms.controller;

// import java.util.List;
// import java.util.stream.Collectors;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

// import com.mct.dms.dto.FormDto;
// import com.mct.dms.entities.Field;
// import com.mct.dms.entities.SectionEntity;
// import com.mct.dms.request.FieldRequest;
// import com.mct.dms.request.FormRequest;
// import com.mct.dms.request.SectionRequest;
// import com.mct.dms.services.FormService;

// import io.swagger.v3.oas.annotations.parameters.RequestBody;

// @RestController
// @RequestMapping("/api/forms")
// public class FormController {

//     @Autowired
//     private FormService formService;

//     @PostMapping("/create")
//     public ResponseEntity<FormDto> createForm(@RequestBody FormRequest formRequest) {
//         // Convert the SectionRequest list to SectionEntity list
//         List<SectionEntity> sectionEntities = formRequest.getSections().stream()
//                 .map(this::convertToSectionEntity)
//                 .collect(Collectors.toList());

//         // Call the service method to create form with sections
//         FormDto formDto = formService.createFormWithSections(formRequest.getFormName(), sectionEntities);

//         return ResponseEntity.ok(formDto);
//     }

//     /**
//      * Helper method to convert SectionRequest to SectionEntity.
//      */
//     private SectionEntity convertToSectionEntity(SectionRequest sectionRequest) {
//         SectionEntity sectionEntity = new SectionEntity();
//         sectionEntity.setTitle(sectionRequest.getTitle());
//         sectionEntity.setHeading(sectionRequest.getHeading());
//         sectionEntity.setFields(sectionRequest.getFields().stream()
//                 .map(this::convertToField)
//                 .collect(Collectors.toList()));
//         return sectionEntity;
//     }

//     /**
//      * Helper method to convert FieldRequest to Field.
//      */
//     private Field convertToField(FieldRequest fieldRequest) {
//         Field field = new Field();
//         field.setQuestion(fieldRequest.getQuestion());
//         field.setType(fieldRequest.getType());
//         field.setOptions(fieldRequest.getOptions());
//         return field;
//     }
// }