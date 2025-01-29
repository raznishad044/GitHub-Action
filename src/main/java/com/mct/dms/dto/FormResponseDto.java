package com.mct.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter@NoArgsConstructor
@AllArgsConstructor
public class FormResponseDto {

    private String formName;
    private List<String> columns;
    private List<Map<String, Object>> responses;
    private Map<String, List<Map<String, Object>>> sectionResponses;
}
