package com.mct.dms.dto;


import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Data
public class DocumentGetDto {

//    public DocumentGetDto(Long id2, String fileName2, List<Long> collect, String createdBy2, Date createdDate2,
//            Long long1, String keyword2, String description2, BigDecimal version2, String comment2,
//            List<Long> notifyUserIds, String filePath2, Date modifiedDate2, Long long2) {
//        //TODO Auto-generated constructor stub
//    }

    private Long id;

    private String fileName;

    private List<Long> assignToDepartmentIds;

    private String createdBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdDate;

    private Long assignToOwnerId;

    private String keyword;

    private String description;
    @JsonSerialize(using = BigDecimalCustomDeserializer.class)
    private BigDecimal version;

    private String comment;

    private List<Long> notifyUser;

    private String filePath;

    private String fileUrl;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date modifiedDate;

    private Long folderId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date documentArchievedDate;


    public DocumentGetDto(Long id, String fileName, List<Long> assignToDepartmentIds, String createdBy, Date createdDate,
                          Long assignToOwnerId, String keyword, String description, BigDecimal version, String comment,
                          List<Long> notifyUser, String filePath, Date modifiedDate, Long folderId) {
        this.id = id;
        this.fileName = fileName;
        this.assignToDepartmentIds = assignToDepartmentIds;
        this.createdBy = createdBy;
        this.createdDate = createdDate;
        this.assignToOwnerId = assignToOwnerId;
        this.keyword = keyword;
        this.description = description;
        this.version = version;
        this.comment = comment;
        this.notifyUser = notifyUser;
        this.filePath = filePath;
        this.modifiedDate = modifiedDate;
        this.folderId = folderId;
    }
}