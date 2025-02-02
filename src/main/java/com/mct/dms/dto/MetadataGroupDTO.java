package com.mct.dms.dto;

import com.mct.dms.entities.MetadataLabel;
import lombok.*;

import java.util.List;

@Setter
@Getter

@Data@AllArgsConstructor@NoArgsConstructor
public class MetadataGroupDTO {

    private String groupName;
    private String description;
    private List<MetadataLabelDTO> labels;

    public void setId(Long id) {
    }
}
