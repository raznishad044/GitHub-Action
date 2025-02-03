package com.mct.dms.dto;


import lombok.*;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor@NoArgsConstructor
@Data
public class MetadataLabelDTO {

    private String labelName;
    private List<MetadataValueDTO> values;


    public void setId(Long id) {

    }
}
