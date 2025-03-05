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

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date modifiedDate;

    private Long folderId;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date documentArchievedDate;

    public <R> DocumentGetDto(Long id, String fileName, R collect, String createdBy, Date createdDate, Long aLong, String keyword, String description, BigDecimal version, String comment, List<Long> notifyUserIds, String filePath, Date modifiedDate, Long aLong1) {
    }
}
