package com.mct.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetadataSearchFilterDTO {
    private String labelName;
    private String value;
    private String type;
}