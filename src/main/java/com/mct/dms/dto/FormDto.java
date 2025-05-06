package com.mct.dms.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FormDto {

    private Long id;
    private String formName;
    private String uuid;
    private List<SectionDto> sections;
    private String description;
    private String formLink;

    private String digitalSignature;

    private String signedContent;

    private String createdBy;

}
