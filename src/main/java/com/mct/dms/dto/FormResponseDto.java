package com.mct.dms.dto;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter@NoArgsConstructor
@AllArgsConstructor
@Data
public class FormResponseDto {

    private String formName;
    private List<String> columns;
    private List<Map<String, Object>> responses;
    private Map<String, List<Map<String, Object>>> sectionResponses;
}
