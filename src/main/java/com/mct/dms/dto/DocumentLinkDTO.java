package com.mct.dms.dto;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.bidimap.AbstractBidiMapDecorator;

@Getter
@Setter
public class DocumentLinkDTO {

    private Long id;
    private String fileName;
    private String filePath;
    private String createdBy;
    private Date createdDate;
    @JsonSerialize(using = BigDecimalCustomDeserializer.class)
    private BigDecimal version;
    private String description;
    private String comment;

    // Constructor
    public DocumentLinkDTO(Long id, String fileName, String filePath, String createdBy, Date createdDate, BigDecimal version, String description, String comment) {
        this.id = id;
        this.fileName = fileName;
        this.filePath = filePath;
        this.createdBy = createdBy;
        this.createdDate = createdDate;
        this.version = version;
        this.description = description;
        this.comment = comment;
    }




}
