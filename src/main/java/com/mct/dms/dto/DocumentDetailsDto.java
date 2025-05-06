package com.mct.dms.dto;

import lombok.*;
import org.apache.commons.lang3.builder.ToStringSummary;

import java.time.LocalDateTime;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class DocumentDetailsDto {
    private String fileName;
    private LocalDateTime date;
    private String dateType; // Indicates whether it's a Modified Date or Created Date
    private String ownerEmail;
    private String fileSize; // Only include the human-readable file size

    public DocumentDetailsDto(String fileName,LocalDateTime date, String dateType, String ownerEmail, String fileSize) {
        this.fileName=fileName;
        this.date = date;
        this.dateType = dateType;
        this.ownerEmail = ownerEmail;
        this.fileSize = fileSize;
    }


}
