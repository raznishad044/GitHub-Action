package com.mct.dms.requestDto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DocumentRequestDto {

    private Long id;
    private String fileName;
    private List<Long> assignToDepartmentIds;
    private String createdBy;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdDate;
    private Long assignToOwnerId;
    private String keyword;
    private String comment;
    private String description;
    @JsonSerialize(using = BigDecimalCustomDeserializer.class)
    private BigDecimal version;
    private List<Long> notifyUsers;
    private List<String> departmentRoles;
    private List<String> notifiedUserRoles;
    private Long folderId;
}

