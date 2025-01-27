package com.mct.dms.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SectionDto {

    private Long id;
    private String title;
    private String heading;
    private List<FieldDto> fields;
    private String description;
    private List<ImageDto> images;

}
