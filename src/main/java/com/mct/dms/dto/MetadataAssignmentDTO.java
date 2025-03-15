package com.mct.dms.dto;

import java.util.List;


public class MetadataAssignmentDTO {
    private Long metadataGroupId;
    private List<MetadataSelectionDTO> selections;

    public Long getMetadataGroupId() {
        return metadataGroupId;
    }

    public void setMetadataGroupId(Long metadataGroupId) {
        this.metadataGroupId = metadataGroupId;
    }

    public List<MetadataSelectionDTO> getSelections() {
        return selections;
    }

    public void setSelections(List<MetadataSelectionDTO> selections) {
        this.selections = selections;
    }

    public MetadataAssignmentDTO(Long metadataGroupId, List<MetadataSelectionDTO> selections) {
        this.metadataGroupId = metadataGroupId;
        this.selections = selections;
    }

    @Override
    public String toString() {
        return "MetadataAssignmentDTO{" +
                "metadataGroupId=" + metadataGroupId +
                ", selections=" + selections +
                '}';
    }

    public MetadataAssignmentDTO() {
    }
}