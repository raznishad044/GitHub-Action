package com.mct.dms.dto;

import java.util.List;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class FormDto {

    private Long id;
    private String formName;
    private String uuid;
    private List<SectionDto> sections;
    private String description;

    private String formLink;




}
