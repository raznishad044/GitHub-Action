package com.mct.dms.dto;

import java.sql.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class DocumentGetDto {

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

    private String description;

    private double version;

    private List<Long> notifyUser;

    // private List<User> users;
}
