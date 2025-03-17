package com.mct.dms.responseDto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DocumentBulkUploadResponse {

    private Long id;
    private String fileName;
    private String filePath;
    private String createdBy;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private Date createdDate;
    @JsonSerialize(using = BigDecimalCustomDeserializer.class)
    private BigDecimal version;
    private String status;
    private String message;

    public DocumentBulkUploadResponse(Long id, String fileName, String success, String s) {
    }

    public DocumentBulkUploadResponse(String originalFilename, boolean b, String invalidFileFormat) {
    }
}
