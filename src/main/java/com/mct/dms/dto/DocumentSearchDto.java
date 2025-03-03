package com.mct.dms.dto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import com.mct.dms.entities.MetadataValue;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Data
public class DocumentSearchDto {
    private String fileName;
    private String createdBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdDate;
    @JsonSerialize(using = BigDecimalCustomDeserializer.class)
    private BigDecimal version;
    private List<MetadataValue> metadataValues = new ArrayList<>();

    // Constructor matching the query projection
    public DocumentSearchDto(String fileName, String createdBy, Date createdDate, BigDecimal version) {
        this.fileName = fileName;
        this.createdBy = createdBy;
        this.createdDate = createdDate;
        this.version = version;
        this.metadataValues = new ArrayList<>();
    }

    // Constructor with all fields
    public DocumentSearchDto(String fileName, String createdBy, Date createdDate,
                             BigDecimal version, List<MetadataValue> metadataValues) {
        this.fileName = fileName;
        this.createdBy = createdBy;
        this.createdDate = createdDate;
        this.version = version;
        this.metadataValues = metadataValues != null ? metadataValues : new ArrayList<>();
    }
}
