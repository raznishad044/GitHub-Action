package com.mct.dms.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class DocumentHistoryDto {

    private String fileName;
    private String modifiedDate;
    private String modifiedBy;
    private String version;

    public DocumentHistoryDto(String fileName,String modifiedDate, String modifiedBy, String version) {
       this.fileName=fileName;
        this.modifiedDate = modifiedDate;
        this.modifiedBy = modifiedBy;
        this.version = version;
    }
}
