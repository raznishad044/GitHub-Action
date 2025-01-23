// package com.mct.dms.services;

// import java.sql.DatabaseMetaData;
// import java.sql.ResultSet;
// import java.sql.SQLException;
// import java.util.ArrayList;
// import java.util.List;
// import java.util.stream.Collectors;

// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.jdbc.core.JdbcTemplate;
// import org.springframework.stereotype.Service;

// import com.mct.dms.dto.FieldDto;
// import com.mct.dms.dto.FormDto;
// import com.mct.dms.dto.SectionDto;
// import com.mct.dms.entities.Field;
// import com.mct.dms.entities.Form;
// import com.mct.dms.entities.SectionEntity;
// import com.mct.dms.repositories.FieldRepository;
// import com.mct.dms.repositories.FormRepository;

// @Service
// public class FormService {
//     @Autowired
//     private FormRepository formRepository;

//     @Autowired
//     private FieldRepository fieldRepository;

//     @Autowired
//     private JdbcTemplate jdbcTemplate;

//      private static final Logger logger = LoggerFactory.getLogger(FormService.class);

//     /**
//      * Create the form and associated fields.
//      */
//     public FormDto createFormWithSections(String formName, List<SectionEntity> sections) {
        
//         logger.info("Creating form with name: " + formName);
//         // Create a new form
//         Form form = new Form();
//         form.setFormName(formName);

//         // Associate sections with the form
//         if (sections != null) {
//             for (SectionEntity section : sections) {
//                 section.setForm(form); // Link section to the form
//             }
//         }
//         form.setSections(sections);

//         // Save the form along with its sections and fields
//         formRepository.save(form);

//         // Dynamically create tables for the form
//        // createDynamicTable(form);

//         // Convert the saved Form entity to FormDTO and return
//         return toFormDto(form);
//     }

//     /**
//      * Dynamically create a table for the form.
//      */
//     private void createDynamicTable(Form form) {
//         String schemaName = "DB"; // Replace with your schema name
//         String formName = form.getFormName();
//         logger.info("Form name received: " + formName);

//         if (formName == null) {
//             throw new IllegalArgumentException("Form name cannot be null");
//         }
//         String tableName = formName.replaceAll("\\s+", "_").toLowerCase();
//         String fullTableName = schemaName + "." + tableName;

//         StringBuilder createTableSql = new StringBuilder(
//             "CREATE TABLE " + fullTableName + " (id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT"
//         );

//         for (SectionEntity section : form.getSections()) {
//             for (Field field : section.getFields()) {
//                 String columnName = field.getQuestion().replaceAll("\\s+", "_").toLowerCase();
//                 if ("textbox".equals(field.getType())) {
//                     createTableSql.append(", ").append(columnName).append(" VARCHAR(255)");
//                 } else if ("radio".equals(field.getType()) || "checkbox".equals(field.getType())) {
//                     for (String option : field.getOptions()) {
//                         String optionColumnName = columnName + "_" + option.replaceAll("\\s+", "_").toLowerCase();
//                         createTableSql.append(", ").append(optionColumnName).append(" BOOLEAN");
//                     }
//                 }
//             }
//         }

//         createTableSql.append(");");
//         System.out.println("Executing SQL: " + createTableSql);
//         jdbcTemplate.execute(createTableSql.toString());
//     }

//     /**
//      * Helper method to get column names from the dynamically created table.
//      */
//     private List<String> getColumnNames(String tableName) {
//         List<String> columnNames = new ArrayList<>();
//         try {
//             DatabaseMetaData metaData = jdbcTemplate.getDataSource().getConnection().getMetaData();
//             ResultSet columns = metaData.getColumns(null, null, tableName, null);
//             while (columns.next()) {
//                 String columnName = columns.getString("COLUMN_NAME").toLowerCase();
//                 columnNames.add(columnName);
//             }
//         } catch (SQLException e) {
//             e.printStackTrace();
//         }
//         return columnNames;
//     }

//     /**
//      * Convert Form entity to FormDTO.
//      */
//     private FormDto toFormDto(Form form) {
//         FormDto dto = new FormDto();
//         dto.setId(form.getId());
//         dto.setFormName(form.getFormName());
//         dto.setSections(
//             form.getSections().stream()
//                 .map(this::toSectionDto)
//                 .collect(Collectors.toList()));
        
//         return dto;
//     }

//     /**
//      * Convert SectionEntity to SectionDTO.
//      */
//     private SectionDto toSectionDto(SectionEntity section) {
//         SectionDto dto = new SectionDto();
//         dto.setId(section.getId());
//         dto.setTitle(section.getTitle());
//         dto.setHeading(section.getHeading());
//         dto.setFields(
//             section.getFields().stream()
//                 .map(this::toFieldDto)
//                 .collect(Collectors.toList())
//         );
//         return dto;
//     }

//     /**
//      * Convert Field entity to FieldDTO.
//      */
//     private FieldDto toFieldDto(Field field) {
//         FieldDto dto = new FieldDto();
//         dto.setId(field.getId());
//         dto.setQuestion(field.getQuestion());
//         dto.setType(field.getType());
//         dto.setOptions(field.getOptions());
//         return dto;
//     }
// }