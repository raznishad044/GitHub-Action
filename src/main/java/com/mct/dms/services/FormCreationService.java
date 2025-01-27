package com.mct.dms.services;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.mct.dms.dto.FieldDto;
import com.mct.dms.dto.FormDto;
import com.mct.dms.dto.ImageDto;
import com.mct.dms.dto.SectionDto;
import com.mct.dms.entities.Field;
import com.mct.dms.entities.Form;
import com.mct.dms.entities.Image;
import com.mct.dms.entities.SectionEntity;
import com.mct.dms.repositories.FormRepository;
import com.mct.dms.repositories.ImageRepository;
import com.mct.dms.repositories.SectionRepository;

@Service
public class FormCreationService {

    @Autowired
    private FormRepository formRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private SectionRepository sectionRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private Environment env;

    @Value("${dms.base-folder-path}")
    private String uploadPath;

    public FormDto createFormWithSections(String formName, List<SectionEntity> sections) {
        // Log the form creation
        System.out.println("Creating form with name: " + formName);

        // Create a new form
        Form form = new Form();
        form.setFormName(formName);

         // Save the form first
          formRepository.save(form);

        // Associate sections with the form
        if (sections != null) {
            for (SectionEntity section : sections) {
                section.setForm(form); 
                sectionRepository.save(section);// Link section to the form
                
                if (section.getFields() != null) {
                    for (Field field : section.getFields()) {
                        field.setSection(section);
                    }
                }
                if (section.getImages() != null) {
                    for (Image image : section.getImages()) {
                        // Save the image to the filesystem
                        saveImageToFileSystem(image);

                        // Save image metadata to the database
                        image.setSection(section);
                        imageRepository.save(image);
                    }
                }
            }
        }
        form.setSections(sections);

        // Save the form along with its sections and fields
        formRepository.save(form);

        // Dynamically create tables for the form
        createDynamicTable(form);

        // Convert the saved Form entity to FormDTO and return
        return toFormDto(form);
    }

    
    private void saveImageToFileSystem(Image image) {
        // Ensure the base folder path exists
        File baseFolder = new File(uploadPath);
        if (!baseFolder.exists()) {
            baseFolder.mkdirs(); // Create directories if they do not exist
        }

        // Get the MultipartFile (image file) from the Image entity
        List<MultipartFile> imageFile = image.getImageFile(); // Assuming Image entity has an imageFile field

        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                // Get the original file name
                String originalFileName = imageFile.get(0).getOriginalFilename();
                Path filePath = Paths.get(uploadPath, originalFileName);

                // Save the file to the specified path
                Files.write(filePath, imageFile.get(0).getBytes());

                // Set the file path in the Image entity
                image.setFilePath(filePath.toString());
                image.setOriginalFileName(originalFileName);
            } catch (IOException e) {
                throw new RuntimeException("Error saving image to file system: " + e.getMessage(), e);
            }
        } else {
            throw new RuntimeException("Uploaded image is empty or null");
        }
    }

         
    private void createDynamicTable(Form form) {
        String schemaName = env.getProperty("spring.datasource.schema", "public"); // Replace with your schema name
        String formName = form.getFormName();
        System.out.println("Form name received: " + formName);

        if (formName == null) {
            throw new IllegalArgumentException("Form name cannot be null");
        }
        String tableName = formName.replaceAll("\\s+", "_").toLowerCase();
        String fullTableName = schemaName + "." + tableName;

        StringBuilder createTableSql = new StringBuilder(
                "CREATE TABLE " + fullTableName + " (id BIGINT AUTO_INCREMENT PRIMARY KEY, user_email VARCHAR(255)"
        );

        for (SectionEntity section : form.getSections()) {
            for (Field field : section.getFields()) {
                String columnName = field.getQuestion().replaceAll("\\s+", "_").toLowerCase();
                createTableSql.append(", ").append(columnName).append(" ");
                
                switch (field.getType().toLowerCase()) {
                    case "text":
                        createTableSql.append("VARCHAR(255)");
                        break;
                    case "number":
                        createTableSql.append("INT");
                        break;

                        case "radio":
                         createTableSql.append("VARCHAR(255)");
                         break;
                    case "checkbox":
                         createTableSql.append("TEXT");
                         break;
                    default:
                        createTableSql.append("VARCHAR(255)");
                        break;
                }
        }
        createTableSql.append(")");

        try {
            jdbcTemplate.execute(createTableSql.toString());
            System.out.println("Table created with name: " + fullTableName);
        } catch (Exception e) {
            System.err.println("Error creating table: " + e.getMessage());
            throw new RuntimeException("Error creating table: " + e.getMessage());
        }
    }
    }
    private FormDto toFormDto(Form form) {
        FormDto formDto = new FormDto();
        formDto.setId(form.getId());
        formDto.setFormName(form.getFormName());
        formDto.setSections(form.getSections().stream()
                .map(this::toSectionDto)
                .collect(Collectors.toList()));
        return formDto;
    }

    private SectionDto toSectionDto(SectionEntity section) {
        SectionDto sectionDto = new SectionDto();
        sectionDto.setTitle(section.getTitle());
        sectionDto.setHeading(section.getHeading());
        sectionDto.setDescription(section.getDescription());
        
        sectionDto.setFields(section.getFields().stream()
                .map(this::toFieldDto)
                .collect(Collectors.toList()));

                 // Map images
        sectionDto.setImages(section.getImages().stream()
        .map(this::toImageDto)
        .collect(Collectors.toList()));
     
        return sectionDto;
    }

    private FieldDto toFieldDto(Field field) {
        FieldDto fieldDto = new FieldDto();
      //  fieldDto.setSubtitle(field.getSubtitle());
      ///  fieldDto.setDescription(field.getDescription());
        fieldDto.setQuestion(field.getQuestion());
        fieldDto.setType(field.getType());
        fieldDto.setOptions(field.getOptions());
        return fieldDto;
    }

    private ImageDto toImageDto(Image image) {
        ImageDto imageDto = new ImageDto();
        imageDto.setImageKey(image.getImageKey()); // Assuming Image entity has a field `imageKey`
        imageDto.setImageTitle(image.getImageTitle());
        imageDto.setFilePath(image.getFilePath()); // Assuming Image entity has a field `imageTitle`
        imageDto.setOriginalFileName(image.getOriginalFileName());
        return imageDto;
    }

    
    

    public void saveUserAnswers(Form form, Map<String, String> answers, String userEmail) {
        String tableName = form.getFormName().replaceAll("\\s+", "_").toUpperCase();

        // Start constructing the SQL for INSERT
        StringBuilder insertSql = new StringBuilder("INSERT INTO " + tableName + " (user_email");
        StringBuilder valuesPlaceholder = new StringBuilder(" VALUES (?");

        // List to hold parameters for the prepared statement
        List<Object> params = new ArrayList<>();
        params.add(userEmail);

        // Process other answers
        for (Map.Entry<String, String> entry : answers.entrySet()) {
            String fieldName = entry.getKey().replaceAll("\\s+", "_").toUpperCase();
            String fieldAnswer = entry.getValue();

            insertSql.append(", ").append(fieldName);
            valuesPlaceholder.append(", ?");
            params.add(fieldAnswer);
        }

        insertSql.append(")");
        valuesPlaceholder.append(")");

        // Final insert SQL
        String finalInsertSql = insertSql.toString() + valuesPlaceholder.toString();

        // Debug output
        System.out.println("Final Insert SQL: " + finalInsertSql);
        System.out.println("Parameters: " + params);

        // Execute the SQL to save the data
        jdbcTemplate.update(finalInsertSql, params.toArray());
    }

    public String getLoggedInUserEmail() {
        // Implement logic to get the logged-in user's email
        // This might involve fetching the user details from the security context or session
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private List<String> getColumnNames(String tableName) {
        List<String> columnNames = new ArrayList<>();
        try (Connection connection = jdbcTemplate.getDataSource().getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            try (ResultSet rs = metaData.getColumns(null, null, tableName, null)) {
                while (rs.next()) {
                    columnNames.add(rs.getString("COLUMN_NAME").toUpperCase());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return columnNames;
    }

    private String sanitizeColumnName(String columnName) {
        return columnName.replaceAll("[^a-zA-Z0-9_]", "_").toUpperCase();
    }

    public Form getFormById(Long formId) {
        Optional<Form> formOptional = formRepository.findById(formId);
        if (formOptional.isPresent()) {
            return formOptional.get();
        } else {
            throw new RuntimeException("Form not found with ID: " + formId);
        }
    }

}
