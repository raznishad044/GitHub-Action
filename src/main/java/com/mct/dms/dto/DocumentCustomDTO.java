package com.mct.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DocumentCustomDTO {
    private String fileName;
    private String createdBy;
    private String createdDate;
    private double version;
    private String value;
    private String departmentName;
    private String fullName;
}