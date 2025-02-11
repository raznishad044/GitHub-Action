package com.mct.dms.dto;


import jakarta.annotation.security.DenyAll;
import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Getter
@Setter
public class MetadataGroup2DTO {

    private Long id;
    private String groupName;
    private String description;
    private List<MetadataLabel2DTO> labels;

}
