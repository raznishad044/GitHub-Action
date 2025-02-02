package com.mct.dms.dto;


import lombok.*;

@AllArgsConstructor@NoArgsConstructor
@Setter@Getter
@Data
public class MetadataValueDTO {

 private Long id;
    private String value;
    private String labelName;
    private String groupName;
}

