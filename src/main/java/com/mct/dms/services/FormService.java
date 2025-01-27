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
import java.util.function.Function;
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
public class FormService {

    

    @Autowired
    private FormRepository formRepository;



    @Autowired
    private SectionRepository sectionRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private Environment env;

    @Value("${dms.base-folder-path}")
    private String uploadPath;



    public FormDto createDynamicForm(String formName, List<SectionEntity> sections, List<MultipartFile> images) {
        // Create or retrieve the form
        Form form = formRepository.findByFormName(formName)
                .orElse(new Form());
        form.setFormName(formName);

        formRepository.save(form);

        // Map images by imageKey (from their filenames)
        Map<String, MultipartFile> imageMap = images.stream()
                .collect(Collectors.toMap(MultipartFile::getOriginalFilename, Function.identity()));

        // Process each section and associate images
        for (SectionEntity section : sections) {
            if (section.getImages() != null) {
                for (Image image : section.getImages()) {
                    MultipartFile file = imageMap.get(image.getImageKey());
                    if (file != null) {
                        // Save file and update image details
                        String filePath = saveImageToFileSystem(file, image.getImageKey());
                        image.setFilePath(filePath);
                        image.setOriginalFileName(file.getOriginalFilename());
                        image.setSection(section);
                    }
                }
            }
            section.setForm(form); // Associate section with form
            sectionRepository.save(section); // Save section in the DB
        }


        // Save the form with the associated sections
        form.setSections(sections);
        formRepository.save(form);
        createDynamicTable(form);

        return toFormDto(form);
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
                String columnName = field.getQuestion().replaceAll("[^a-zA-Z0-9_]", "_").toLowerCase();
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


    private String saveImageToFileSystem(MultipartFile file, String imageKey) {
        try {
            // Create upload directory if it doesn't exist
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // Save the file to the file system
            String fileExtension = getFileExtension(file.getOriginalFilename());
            String sanitizedFileName = imageKey + fileExtension;
            Path filePath = uploadDir.resolve(sanitizedFileName);
            Files.write(filePath, file.getBytes());

            return filePath.toString();
        } catch (IOException e) {
            throw new RuntimeException("Error saving image: " + e.getMessage(), e);
        }
    }

    private String getFileExtension(String fileName) {
        return fileName.substring(fileName.lastIndexOf("."));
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
        sectionDto.setImages(section.getImages().stream()
                .map(this::toImageDto)
                .collect(Collectors.toList()));
        return sectionDto;
    }

    private FieldDto toFieldDto(Field field) {
        FieldDto fieldDto = new FieldDto();
        fieldDto.setQuestion(field.getQuestion());
        fieldDto.setType(field.getType());
        fieldDto.setOptions(field.getOptions());
        return fieldDto;
    }

    private ImageDto toImageDto(Image image) {
        ImageDto imageDto = new ImageDto();
        imageDto.setImageKey(image.getImageKey());
        imageDto.setImageTitle(image.getImageTitle());
        imageDto.setFilePath(image.getFilePath());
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

    public Form getFormByFormName(String formName) {
     return   formRepository.getFormByFormName(formName);
    }


    public Form getFormById(Long formId) {
    return formRepository.getFormById(formId);
    }
}