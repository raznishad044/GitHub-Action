package com.mct.dms.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor@NoArgsConstructor
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MetadataLabelDTO {

    private Long id;

    private String labelName;
    private List<MetadataValueDTO> values;
    private List<MetadataTypeDTO> type;
    List<MetadataType2DTO> type2DTOS;



}
