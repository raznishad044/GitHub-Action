package com.mct.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentUnifiedDto {
    private String fileName;
    private LocalDateTime date;
    private String dateType;
    private String fileSize;
    private String user;
}
