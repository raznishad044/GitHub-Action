package com.mct.dms.dto;

import java.util.Date;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DocumentLinkDTO {

    private Long id;
    private String fileName;
    private String filePath;
    private String createdBy;
    private Date createdDate;
    private double version;
    private String description;
    private String comment;

    // Constructor
    public DocumentLinkDTO(Long id, String fileName, String filePath, String createdBy, Date createdDate, double version,String description,String comment) {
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
