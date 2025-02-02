package com.mct.dms.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnhancedMetadataAssignmentDTO {
    private Long metadataGroupId;
    private String metadataGroupName;

    private List<Long> documentIds;
    private List<String> documentNames;
    private List<Long> folderIds;
    private List<String> folderPaths;

    @NotNull
    @NotEmpty
    private List<MetadataSelectionDTO> selections;
}
