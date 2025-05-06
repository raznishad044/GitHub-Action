package com.mct.dms.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;

import java.math.BigDecimal;



public class DocumentCustomDTO {
    private Long id;
    private String fileName;
    private String createdBy;
    private String createdDate;
    @JsonSerialize(using = BigDecimalCustomDeserializer.class)
    private BigDecimal version;
    private String value;
    private String departmentName;
    private String fullName;

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    public BigDecimal getVersion() {
        return version;
    }

    public void setVersion(BigDecimal version) {
        this.version = version;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DocumentCustomDTO(Long id, String fileName, String createdBy, String createdDate, BigDecimal version, String value, String departmentName, String fullName) {
        this.id = id;
        this.fileName = fileName;
        this.createdBy = createdBy;
        this.createdDate = createdDate;
        this.version = version;
        this.value = value;
        this.departmentName = departmentName;
        this.fullName = fullName;
    }

    @Override
    public String toString() {
        return "DocumentCustomDTO{" +
                "id=" + id +
                ", fileName='" + fileName + '\'' +
                ", createdBy='" + createdBy + '\'' +
                ", createdDate='" + createdDate + '\'' +
                ", version=" + version +
                ", value='" + value + '\'' +
                ", departmentName='" + departmentName + '\'' +
                ", fullName='" + fullName + '\'' +
                '}';
    }

    public DocumentCustomDTO() {
    }
}