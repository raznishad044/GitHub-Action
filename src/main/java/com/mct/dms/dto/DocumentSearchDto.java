package com.mct.dms.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import com.mct.dms.entities.MetadataValue;


public class DocumentSearchDto {
    private Long id;
    private String fileName;
    private String createdBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdDate;
    @JsonSerialize(using = BigDecimalCustomDeserializer.class)
    private BigDecimal version;
    private List<MetadataValue> metadataValues = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // Constructor matching the query projection
    public DocumentSearchDto(Long id,String fileName, String createdBy, LocalDateTime createdDate, BigDecimal version) {
         this.id=id;
        this.fileName = fileName;
        this.createdBy = createdBy;
        this.createdDate = createdDate;
        this.version = version;
        this.metadataValues = new ArrayList<>();
    }

    // Constructor with all fields
    public DocumentSearchDto(Long id,String fileName, String createdBy, LocalDateTime createdDate,
                             BigDecimal version, List<MetadataValue> metadataValues) {
       this.id=id;
        this.fileName = fileName;
        this.createdBy = createdBy;
        this.createdDate = createdDate;
        this.version = version;
        this.metadataValues = metadataValues != null ? metadataValues : new ArrayList<>();
    }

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

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public BigDecimal getVersion() {
        return version;
    }

    public void setVersion(BigDecimal version) {
        this.version = version;
    }

    public List<MetadataValue> getMetadataValues() {
        return metadataValues;
    }

    public void setMetadataValues(List<MetadataValue> metadataValues) {
        this.metadataValues = metadataValues;
    }

    public DocumentSearchDto() {
    }

    @Override
    public String toString() {
        return "DocumentSearchDto{" +
                "id=" + id +
                ", fileName='" + fileName + '\'' +
                ", createdBy='" + createdBy + '\'' +
                ", createdDate=" + createdDate +
                ", version=" + version +
                ", metadataValues=" + metadataValues +
                '}';
    }
}
