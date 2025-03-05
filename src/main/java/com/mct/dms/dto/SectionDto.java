package com.mct.dms.dto;

import java.util.List;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class SectionDto {

    private Long id;
    private String title;
    private String heading;
    private String description;
    private List<FieldDto> fields;
    private List<ImageDto> images;
    private List<TableEntityDto> tableEntities;

}
