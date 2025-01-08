package com.mct.dms.services;

import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.mct.dms.entities.Field;
import com.mct.dms.entities.Form;
import com.mct.dms.repositories.FieldRepository;
import com.mct.dms.repositories.FormRepository;

@Service
public class FormService {
    @Autowired
    private FormRepository formRepository;
    @Autowired
    private FieldRepository fieldRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    // Create the form and associated fields
    public Form createForm(String title, List<Field> fields) {
        Form form = new Form();
        form.setTitle(title);
        form.setFields(fields);
        // Save form and fields
        formRepository.save(form);
        // Dynamically create the table for this form
        createDynamicTable(form);
        return form;
    }
    // Create dynamic table based on form's fields
    // private void createDynamicTable(Form form) {
    //     String tableName = form.getTitle().replaceAll("\\s+", "_").toLowerCase(); // sanitize table name
    //     StringBuilder createTableSql = new StringBuilder("CREATE TABLE " + tableName + " (id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT");
    //     // Add fields based on form fields
    //     for (Field field : form.getFields()) {
    //         String columnName = field.getName().replaceAll("\\s+", "_").toLowerCase();
    //         if ("textbox".equals(field.getType())) {
    //             createTableSql.append(", ").append(columnName).append(" VARCHAR(255)");
    //         } else if ("radio".equals(field.getType()) || "checkbox".equals(field.getType())) {
    //             for (String option : field.getOptions()) {
    //                 String optionColumnName = columnName + "_" + option.replaceAll("\\s+", "_").toLowerCase();
    //                 createTableSql.append(", ").append(optionColumnName).append(" BOOLEAN");
    //             }
    //         }
    //     }
    //     createTableSql.append(");"); // Close the CREATE TABLE statement
    //     // Execute the SQL to create the table dynamically
    //     jdbcTemplate.execute(createTableSql.toString());
    // }

    private void createDynamicTable(Form form) {
        // Define the schema name
        String schemaName = "DB"; // Replace with your schema name
    
        // Sanitize table name
        String tableName = form.getTitle().replaceAll("\\s+", "_").toLowerCase();
        String fullTableName = schemaName + "." + tableName; // Include schema in table name
    
        // Start creating the SQL statement
        StringBuilder createTableSql = new StringBuilder(
            "CREATE TABLE " + fullTableName + " (id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT"
        );
    
        // Add fields based on form fields
        for (Field field : form.getFields()) {
            String columnName = field.getName().replaceAll("\\s+", "_").toLowerCase();
            if ("textbox".equals(field.getType())) {
                createTableSql.append(", ").append(columnName).append(" VARCHAR(255)");
            } else if ("radio".equals(field.getType()) || "checkbox".equals(field.getType())) {
                for (String option : field.getOptions()) {
                    String optionColumnName = columnName + "_" + option.replaceAll("\\s+", "_").toLowerCase();
                    createTableSql.append(", ").append(optionColumnName).append(" BOOLEAN");
                }
            }
        }
    
        createTableSql.append(");"); // Close the CREATE TABLE statement
    
        // Log the SQL for debugging purposes
        System.out.println("Executing SQL: " + createTableSql);
    
        // Execute the SQL to create the table dynamically
        jdbcTemplate.execute(createTableSql.toString());
    }
    



    // Save user answers to the dynamically created table
    public void saveUserAnswers(Form form, Map<String, String> answers) {
        String tableName = form.getTitle().replaceAll("\\s+", "_").toLowerCase();
        List<String> columnNames = getColumnNames(tableName);
    
        // if (columnNames.isEmpty()) {
        //     System.err.println("No columns found for table: " + tableName);
        //     return;
        // }
    
        // Start constructing the SQL for INSERT
        StringBuilder insertSql = new StringBuilder("INSERT INTO " + tableName + " (");
        StringBuilder valuesPlaceholder = new StringBuilder(" VALUES (");
        List<Object> params = new ArrayList<>();
    
        // Process user_id
        if (answers.containsKey("user_id") && answers.get("user_id") != null) {
            insertSql.append("user_id, ");
            valuesPlaceholder.append("?, ");
            params.add(Long.valueOf(answers.get("user_id")));
            answers.remove("user_id");
        }
    
        // Process other answers
        for (Map.Entry<String, String> entry : answers.entrySet()) {
            String fieldName = entry.getKey().replaceAll("\\s+", "_").toLowerCase();
            String fieldAnswer = entry.getValue();
    
            if (!columnNames.contains(fieldName)) {
                System.out.println("Warning: Column not found for: " + fieldName);
                continue;
            }
    
            insertSql.append(fieldName).append(", ");
            valuesPlaceholder.append("?, ");
    
            if ("true".equalsIgnoreCase(fieldAnswer)) {
                params.add(1);
            } else if ("false".equalsIgnoreCase(fieldAnswer)) {
                params.add(0);
            } else {
                params.add(fieldAnswer);
            }
        }
    
        // Finalize SQL
        if (params.isEmpty()) {
            System.err.println("No valid data to insert.");
            return;
        }
    
        insertSql.setLength(insertSql.length() - 2); // Remove trailing comma
        valuesPlaceholder.setLength(valuesPlaceholder.length() - 2); // Remove trailing comma
        insertSql.append(")");
        valuesPlaceholder.append(");");
    
        String finalInsertSql = insertSql.toString() + valuesPlaceholder.toString();
        System.out.println("Final Insert SQL: " + finalInsertSql);
        System.out.println("Parameters: " + params);
    
        // Execute SQL
        try {
            jdbcTemplate.update(finalInsertSql, params.toArray());
        } catch (Exception e) {
            System.err.println("Error executing SQL: " + finalInsertSql);
            e.printStackTrace();
        }
    }
    
    // Helper method to get column names from the dynamically created table
    private List<String> getColumnNames(String tableName) {
        List<String> columnNames = new ArrayList<>();
        try {
            DatabaseMetaData metaData = jdbcTemplate.getDataSource().getConnection().getMetaData();
            ResultSet columns = metaData.getColumns(null, null, tableName, null);
            while (columns.next()) {
                String columnName = columns.getString("COLUMN_NAME").toLowerCase();
                columnNames.add(columnName);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return columnNames;
    }
    // Get the form by title
    public Form getFormByTitle(String title) {
        return formRepository.findByTitle(title);
    }
}






