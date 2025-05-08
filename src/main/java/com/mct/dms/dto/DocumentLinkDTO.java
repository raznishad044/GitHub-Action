package com.mct.dms.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class DocumentLinkDTO {


    private Long id;
    private String fileName;
    private String filePath;
    private String createdBy;
    private LocalDateTime createdDate;
    @JsonSerialize(using = BigDecimalCustomDeserializer.class)
    private BigDecimal version;
    private String description;
    private String comment;


}
