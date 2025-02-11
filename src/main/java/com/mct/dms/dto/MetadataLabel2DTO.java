package com.mct.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@AllArgsConstructor
@NoArgsConstructor
@Data
public class MetadataLabel2DTO {


    private Long id;
    private String labelName;
    private List<String> type; // Changed to List<String> instead of List<MetadataTypeDTO>

}
