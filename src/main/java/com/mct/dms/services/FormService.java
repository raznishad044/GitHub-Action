package com.mct.dms.services;

import com.mct.dms.dto.*;
import com.mct.dms.entities.*;
import com.mct.dms.exceptions.DuplicateColumnNameException;
import com.mct.dms.exceptions.DuplicateFormNameException;
import com.mct.dms.repositories.*;
import com.mct.dms.repositories.digitalSignature.KeyPairRepository;
import com.mct.dms.security.UrlUtil;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
public class FormService {

    private static final Logger log = LoggerFactory.getLogger(FormService.class);

    @Autowired
    private FormRepository formRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SectionRepository sectionRepository;

    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private Environment env;

    @Value("${files.storage}")
    private String uploadPath;

    @Value("${app.base-url-frontend}")
    private String baseFormLink;

    @Autowired
    private FieldRepository fieldRepository;

    @Autowired
    private TableEntityRepository tableEntityRepository;

    @Autowired
    private TableQuestionRepository tableQuestionRepository;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private FormSignatureService  formSignatureService ; // Inject DigitalSignatureService

    private String generateFormLink() {
        String dynamicBaseUrl = UrlUtil.getDynamicBaseUrl();
        return dynamicBaseUrl + "/dms_form/";
    }


//    @PostConstruct
//    public void init() {  BASE_FORM_LINK = baseFormLink + "/dms_form/";
//    }

    @Autowired
    private KeyPairRepository keyPairRepository;

    @Transactional
    public FormDto createDynamicForm(String formName, String description, List<SectionEntity> sections, List<MultipartFile> images, String digitalSignatureText) {
        try {
            // Validate input data
            if (formName == null || formName.isEmpty()) {
                throw new IllegalArgumentException("Form name cannot be null or empty");
            }
            String loggedInUserEmail = getLoggedInUserEmail();

            // Check for duplicate form name
            if (formRepository.findByFormNameAndCreatedBy(formName, loggedInUserEmail).isPresent()) {
                throw new RuntimeException("You already have a form with the name " + formName + ".");
            }

            Form form = new Form();
            String uuid = UUID.randomUUID().toString();

            // Append UUID to the form name
            String uniqueFormName = formName + "_" + uuid.replaceAll("-", "");
            form.setFormName(uniqueFormName);
            form.setDescription(description);
            form.setUuid(uuid);
            form.setFormLink(generateFormLink() + uuid);
            form.setCreatedBy(loggedInUserEmail);
            form.setCreateDate(LocalDateTime.now());
            String digitalSignature = formSignatureService.signForm(digitalSignatureText, loggedInUserEmail);

            form.setDigitalSignature(digitalSignature);
            form.setSignedContent(digitalSignatureText);

            auditLogService.logAction("Form created", "Form", form.getId(), loggedInUserEmail);


            // Check if images are provided
            Map<String, MultipartFile> imageMap = Collections.emptyMap();
            if (images != null && !images.isEmpty()) {
                imageMap = images.stream()
                        .collect(Collectors.toMap(MultipartFile::getOriginalFilename, Function.identity()));
            }

            // ➕ Add 'submittedBy' as a question in the first section
            if (!sections.isEmpty()) {
                Field submittedByField = new Field();
                submittedByField.setQuestion("submittedby");
                submittedByField.setType("text"); // or "email" as per your requirement
                //   submittedByField.setRequired(true);

                SectionEntity firstSection = sections.get(0);
                submittedByField.setSection(firstSection);

                if (firstSection.getFields() == null) {
                    firstSection.setFields(new ArrayList<>());
                }
                firstSection.getFields().add(0, submittedByField); // Add at the beginning
            }



            // Process each section and associate images
            for (SectionEntity section : sections) {
                section.setForm(form); // Associate section with form
                sectionRepository.save(section);

                if (section.getImages() != null) {
                    for (Image image : section.getImages()) {
                        MultipartFile file = imageMap.get(image.getImageKey());
                        if (file != null) {
                            // Save file and update image details
                            String filePath = saveImageToFileSystem(file, image.getImageKey());
                            image.setFilePath(filePath);
                            image.setOriginalFileName(file.getOriginalFilename());
                            image.setSection(section);
                            imageRepository.save(image);
                        }
                    }
                }

                // Associate fields with the section
                for (Field field : section.getFields()) {

                    field.setSection(section);
                    fieldRepository.save(field);

                }

                //  sectionRepository.save(section); // Save section in the DB


                if (section.getTableEntities() != null) {
                    for (TableEntity tableEntity : section.getTableEntities()) {
                        if (tableEntity.getTableName() != null) {
                            String tableNameWithUuid = tableEntity.getTableName() + "_" + uuid.replaceAll("-", "");
                            tableEntity.setTableName(tableNameWithUuid);

                            tableEntity.setSectionEntity(section);
                            tableEntityRepository.save(tableEntity);

                            // Now save the TableQuestions
                            for (TableQuestion question : tableEntity.getTableQuestions()) {
                                question.setTableEntity(tableEntity);
                                createTableForSection(section, tableEntity);
                                tableQuestionRepository.save(question);
                            }
                        }
                    }
                }
            }

            // Save the form with the associated sections
            form.setSections(sections);
            formRepository.save(form);
            createDynamicTable(form);
            auditLogService.logAction("Form created", "Form", form.getId(), loggedInUserEmail);
            return toFormDto(form);
        } catch (IllegalArgumentException e) {
            log.error("Validation error: {}", e.getMessage());
            throw e; // Rethrow to trigger rollback
        } catch (DuplicateFormNameException e) {
            log.error("Duplicate form name error: {}", e.getMessage());
            throw e; // Rethrow to trigger rollback
        } catch (DuplicateColumnNameException e) {
            log.error("Duplicate column name error: {}", e.getMessage());
            throw e; // Rethrow to trigger rollback
        }catch (Exception e) {
            log.error("Error creating form: {}", e.getMessage());
            throw new RuntimeException("Error creating form: " + e.getMessage());
        }
    }

    @Transactional
    private void createDynamicTable(Form form) {
        String schemaName = env.getProperty("spring.datasource.schema", "public"); // Replace with your schema name
        String formName = form.getFormName();
        String uuid = form.getUuid();
        System.out.println("Form name received: " + formName);
        // Construct table name without UUID
        String tableName = formName.replaceAll("[^a-zA-Z0-9_]", "_").toLowerCase();
        String fullTableName = schemaName + "." + tableName;

        // Check if the table already exists
        if (doesTableExist(fullTableName)) {
            throw new RuntimeException("Table with name " + fullTableName + " already exists.");
        }

        StringBuilder createTableSql = new StringBuilder(
                "CREATE TABLE " + fullTableName + " (id BIGINT AUTO_INCREMENT PRIMARY KEY, user_email VARCHAR(255)"
        );

        Set<String> columnNames = new HashSet<>();
        List<String> duplicateColumns = new ArrayList<>();

        for (SectionEntity section : form.getSections()) {
            for (Field field : section.getFields()) {
                String columnName = field.getQuestion().replaceAll("[^a-zA-Z0-9_]", "_").toLowerCase();

                // Ensure the column name is unique
                if (columnNames.contains(columnName)) {
                    duplicateColumns.add(columnName);
                    //  continue;
                } else {
                    columnNames.add(columnName);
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
        }
        createTableSql.append(")");

        // If there are duplicate columns, throw an exception
        if (!duplicateColumns.isEmpty()) {
            throw new DuplicateColumnNameException("Duplicate column names detected: " + String.join(", ", duplicateColumns) + ". Column names must be unique.");
        }

        try {
            jdbcTemplate.execute(createTableSql.toString());
            log.info("Table created with name: {}", fullTableName);
        } catch (Exception e) {
            log.error("Error creating table: {}", e.getMessage(), e);
            throw new RuntimeException("Error creating table: " + e.getMessage());
        }
    }
    private boolean doesTableExist(String tableName) {
        try (Connection connection = jdbcTemplate.getDataSource().getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            try (ResultSet rs = metaData.getTables(null, null, tableName, null)) {
                return rs.next();
            }
        } catch (SQLException e) {
            log.error("Error checking if table exists: {}", e.getMessage(), e);
            throw new RuntimeException("Error checking if table exists: " + e.getMessage());
        }
    }

    @Transactional
    private void createTableForSection(SectionEntity section,TableEntity tableEntity) {
        String schemaName = env.getProperty("spring.datasource.schema", "public");
        String uuid=section.getForm().getUuid();
        String fullTableName = tableEntity.getTableName() ;


        StringBuilder createTableSql = new StringBuilder(
                "CREATE TABLE IF NOT EXISTS " + fullTableName + " (id BIGINT AUTO_INCREMENT PRIMARY KEY, user_email VARCHAR(255)"
        );

        for (TableQuestion question : tableEntity.getTableQuestions()) {
            String columnName = question.getQuestions().replaceAll("[^a-zA-Z0-9_]", "_").toLowerCase();
            createTableSql.append(", ").append(columnName).append(" VARCHAR(255)");

            question.setTableEntity(tableEntity);
            tableQuestionRepository.save(question);
        }
        createTableSql.append(")");

        try {
            jdbcTemplate.execute(createTableSql.toString());
            log.info("Table created for section with name: {}", fullTableName);
        } catch (Exception e) {
            log.error("Error creating table for section: {}", e.getMessage(), e);
            throw new RuntimeException("Error creating table for section: " + e.getMessage());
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
        formDto.setUuid(form.getUuid());
        formDto.setFormLink(form.getFormLink());
        formDto.setDescription(form.getDescription());
        formDto.setCreatedBy(form.getCreatedBy());
        // Decode the Base64-encoded digital signature
        //  String decodedSignature = new String(Base64.getDecoder().decode(form.getDigitalSignature()));
        formDto.setDigitalSignature(form.getDigitalSignature());
        formDto.setSignedContent(form.getSignedContent());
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
        sectionDto.setTableEntities(section.getTableEntities().stream()
                .map(this::toTableEntityDto)
                .collect(Collectors.toList()));
        return sectionDto;  }


    private FieldDto toFieldDto(Field field) {
        FieldDto fieldDto = new FieldDto();
        fieldDto.setQuestion(field.getQuestion());
        fieldDto.setType(field.getType());
        fieldDto.setOptions(field.getOptions());
        return fieldDto; }

    private ImageDto toImageDto(Image image) {
        ImageDto imageDto = new ImageDto();
        imageDto.setImageKey(image.getImageKey());
        imageDto.setImageTitle(image.getImageTitle());
        imageDto.setFilePath(image.getFilePath());
        imageDto.setOriginalFileName(image.getOriginalFileName());
        return imageDto;  }


    private TableEntityDto toTableEntityDto(TableEntity tableEntity) {
        TableEntityDto tableEntityDto = new TableEntityDto();
        tableEntityDto.setId(tableEntity.getId());
        tableEntityDto.setTableName(tableEntity.getTableName());
        tableEntityDto.setTableTitle(tableEntity.getTableTitle());
        tableEntityDto.setTableQuestions(tableEntity.getTableQuestions().stream()
                .map(this::toTableQuestionDto)
                .collect(Collectors.toList()));
        return tableEntityDto; }

    private TableQuestionDto toTableQuestionDto(TableQuestion tableQuestion) {
        TableQuestionDto tableQuestionDto = new TableQuestionDto();
        tableQuestionDto.setId(tableQuestion.getId());
        tableQuestionDto.setQuestions(tableQuestion.getQuestions());
        return tableQuestionDto;   }


    public String getLoggedInUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String adUserPrincipalName= authentication.getName(); // Assuming the username is the email

        return userRepository.findByAdUserPrincipalName(adUserPrincipalName)
                .map(User::getEmail) // Assuming User entity has a getEmail() method
                .orElseThrow(() -> new RuntimeException("User not found with username: " + adUserPrincipalName));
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
        return formRepository.getFormByFormName(formName);
    }


    public Form getFormById(Long formId) {

        return formRepository.getFormById(formId);
    }


    @Transactional
    public void saveFormResponses(Long formId, Map<String, String> fieldAnswers, Map<String, Map<String, String>> tableAnswers, String userEmail) {
        Form form = formRepository.getFormById(formId);
        if (form == null) {
            throw new IllegalArgumentException("Form not found with ID: " + formId);
        }

        String uuid=form.getUuid();
        String tableName = form.getFormName().replaceAll("\\s+", "_").toLowerCase();

        // Save field answers
        StringBuilder insertSql = new StringBuilder("INSERT INTO " + tableName + " (user_email");
        StringBuilder valuesPlaceholder = new StringBuilder(" VALUES (?");

        List<Object> params = new ArrayList<>();
        params.add(userEmail);

        for (SectionEntity section : form.getSections()) {
            for (Field field : section.getFields()) {
                String columnName = field.getQuestion().replaceAll("[^a-zA-Z0-9_]", "_").toLowerCase();
                insertSql.append(", ").append(columnName);
                valuesPlaceholder.append(", ?");
                params.add(fieldAnswers.getOrDefault(field.getQuestion(), ""));
            }
        }

        insertSql.append(")");
        valuesPlaceholder.append(")");

        String finalInsertSql = insertSql.toString() + valuesPlaceholder.toString();
        jdbcTemplate.update(finalInsertSql, params.toArray());

        // Save table question answers
        for (SectionEntity section : form.getSections()) {
            for (TableEntity tableEntity : section.getTableEntities()) {
                String tableEntityName = tableEntity.getTableName();
                Map<String, String> tableEntityAnswers = tableAnswers.getOrDefault(tableEntityName, new HashMap<>());

                StringBuilder tableInsertSql = new StringBuilder("INSERT INTO " + tableEntityName + " (user_email");
                StringBuilder tableValuesPlaceholder = new StringBuilder(" VALUES (?");

                List<Object> tableParams = new ArrayList<>();
                tableParams.add(userEmail);

                for (TableQuestion question : tableEntity.getTableQuestions()) {
                    String columnName = question.getQuestions().replaceAll("[^a-zA-Z0-9_]", "_").toLowerCase();
                    tableInsertSql.append(", ").append(columnName);
                    tableValuesPlaceholder.append(", ?");
                    tableParams.add(tableEntityAnswers.getOrDefault(question.getQuestions(), ""));
                }

                tableInsertSql.append(")");
                tableValuesPlaceholder.append(")");

                String finalTableInsertSql = tableInsertSql.toString() + tableValuesPlaceholder.toString();
                jdbcTemplate.update(finalTableInsertSql, tableParams.toArray());
            }
        }
    }

    public Form getFormByUuid(String uuid) {
        return formRepository.findByUuid(uuid);

    }

    public Map<String, Object> getFormColumnsWithResponses(Long formId) {
        Form form = formRepository.getFormById(formId);
        if (form == null) {
            throw new IllegalArgumentException("Form not found with ID: " + formId);
        }

        String tableName = form.getFormName().replaceAll("\\s+", "_").toLowerCase();
        log.info("Querying table: {}", tableName);

        // Retrieve responses from the database
        List<Map<String, Object>> responses = getFormResponses(tableName);
        //  logger.info("Retrieved responses: {}", responses);

        Map<String, List<Map<String, Object>>> sectionResponses = new HashMap<>();
        for (SectionEntity section : form.getSections()) {
            for (TableEntity tableEntity : section.getTableEntities()) {
                String sectionTableName = tableEntity.getTableName();
                List<Map<String, Object>> sectionTableResponses = getFormResponses(sectionTableName);
                sectionResponses.put(sectionTableName, sectionTableResponses);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("formName", form.getFormName());
        // result.put("columns", columnNames);
        result.put("responses", responses);
        result.put("sectionResponses", sectionResponses);

        return result;
    }

    private List<Map<String, Object>> getFormResponses(String tableName) {
        String sql = "SELECT * FROM " + tableName;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Map<String, Object> row = new HashMap<>();
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                row.put(metaData.getColumnName(i), rs.getObject(i));
            }
            return row;
        });
    }

    @Transactional
    public void deleteForm(Long formId) {
        Form form = formRepository.getFormById(formId);
        if (form == null) {
            throw new IllegalArgumentException("Form not found with ID: " + formId);
        }

        String loggedInUserEmail = getLoggedInUserEmail();

        // Delete dynamic tables
        String mainTableName = form.getFormName().replaceAll("\\s+", "_").toLowerCase();
        dropTableIfExists(mainTableName);

        for (SectionEntity section : form.getSections()) {
            for (TableEntity tableEntity : section.getTableEntities()) {
                String sectionTableName = tableEntity.getTableName();
                dropTableIfExists(sectionTableName);

                tableQuestionRepository.deleteAll(tableEntity.getTableQuestions());

            }   // Delete table entities
            tableEntityRepository.deleteAll(section.getTableEntities());

            // Delete fields
            fieldRepository.deleteAll(section.getFields());

            // Delete images
            imageRepository.deleteAll(section.getImages());
        }

        // Delete sections
        sectionRepository.deleteAll(form.getSections());

        // Delete related entities
        formRepository.delete(form);

        auditLogService.logAction("DELETE_FORM", "Form", formId, loggedInUserEmail);

    }

    private void dropTableIfExists(String tableName) {
        String sql = "DROP TABLE IF EXISTS " + tableName;
        try {
            jdbcTemplate.execute(sql);
            log.info("Dropped table: {}", tableName);
        } catch (Exception e) {
            log.error("Error dropping table: {}", e.getMessage(), e);
            throw new RuntimeException("Error dropping table: " + e.getMessage());
        }
    }

    public List<Form> getAll()
    {
        return formRepository.findAll();
    }
    public List<FormDto> getFormsByCreatedBy(String createdBy) {
        log.info("Fetching forms created by user: {}", createdBy);

        // Fetch forms created by the specified user
        List<Form> forms = formRepository.findFormsByCreatedBy(createdBy);

        return forms.stream()
                .map(this::toFormDtos)
                .collect(Collectors.toList());
    }

    private FormDto toFormDtos(Form form) {
        FormDto formDto = new FormDto();
        formDto.setId(form.getId());
        formDto.setFormName(form.getFormName());
        formDto.setUuid(form.getUuid());
        formDto.setFormLink(form.getFormLink());
        formDto.setDescription(form.getDescription());
        formDto.setCreatedBy(form.getCreatedBy());
        // Decode the Base64-encoded digital signature
        //  String decodedSignature = new String(Base64.getDecoder().decode(form.getDigitalSignature()));
        // Decode the Base64-encoded digital signature only if it's not null
        if (form.getDigitalSignature() != null && !form.getDigitalSignature().isEmpty()) {
            try {
                String decodedSignature = new String(Base64.getDecoder().decode(form.getDigitalSignature()), StandardCharsets.UTF_8);
                formDto.setDigitalSignature(decodedSignature);
            } catch (IllegalArgumentException e) {
                log.error("Invalid Base64 string: {}", form.getDigitalSignature(), e);
                formDto.setDigitalSignature("Invalid Signature");
            }
        } else {
            formDto.setDigitalSignature(null); // or set a default value if needed
        }

        formDto.setSignedContent(form.getSignedContent());
        formDto.setSections(form.getSections().stream()
                .map(this::toSectionDto)
                .collect(Collectors.toList()));
        return formDto;
    }


}
