package com.mct.dms.dto;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentRequestDto {

    private Long id;

    private String fileName;

    // List of department IDs
    private List<Long> assignToDepartmentIds;

    private String createdBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdDate;

    // Owner user ID
    private Long assignToOwnerId;

    private String keyword;

    private String comment;

    private String description;

    @JsonSerialize(using = BigDecimalCustomDeserializer.class)
    private BigDecimal version;

    // List of user IDs for notifications
    private List<Long> notifyUsers;

    // For storing file as a Base64 encoded string
    private String fileData;

    private List<String> departmentRoles; // Roles for each department
    private List<String> notifiedUserRoles; // Roles for each notified user

    private Long folderId;

    // Permissions for the document
    // private Set<PermissionForDocumentDTO> permissions;
}
