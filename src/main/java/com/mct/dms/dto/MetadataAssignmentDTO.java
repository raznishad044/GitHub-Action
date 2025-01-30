package com.mct.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MetadataAssignmentDTO {
    private Long metadataGroupId;
    private List<MetadataSelectionDTO> selections;
}