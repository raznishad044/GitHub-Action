package com.mct.dms.dto;


import lombok.*;

@NoArgsConstructor
@Setter@Getter
@Data
public class MetadataValueDTO {

    private Long id;
    private String value;
    private String labelName;
    private String groupName;

    // Constructor for custom mapping (if needed)
    public MetadataValueDTO(Long id, String value) {
        this.id = id;
        this.value = value;
    }

    public MetadataValueDTO(Long id, String value, String s, String s1) {
    }
}

