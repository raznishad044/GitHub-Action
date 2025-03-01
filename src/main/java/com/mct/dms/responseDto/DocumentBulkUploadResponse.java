package com.mct.dms.responseDto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentBulkUploadResponse {

    private Long id;
    private String fileName;
    private String filePath;
    private String createdBy;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private Date createdDate;
    private BigDecimal version;
    private String status;
    private String message;

    public DocumentBulkUploadResponse(Long id, String fileName, String success, String s) {
    }
}
