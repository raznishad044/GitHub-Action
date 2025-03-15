package com.mct.dms.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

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

    public Long getMetadataGroupId() {
        return metadataGroupId;
    }

    public void setMetadataGroupId(Long metadataGroupId) {
        this.metadataGroupId = metadataGroupId;
    }

    public String getMetadataGroupName() {
        return metadataGroupName;
    }

    public void setMetadataGroupName(String metadataGroupName) {
        this.metadataGroupName = metadataGroupName;
    }

    public List<Long> getDocumentIds() {
        return documentIds;
    }

    public void setDocumentIds(List<Long> documentIds) {
        this.documentIds = documentIds;
    }

    public List<String> getDocumentNames() {
        return documentNames;
    }

    public void setDocumentNames(List<String> documentNames) {
        this.documentNames = documentNames;
    }

    public List<Long> getFolderIds() {
        return folderIds;
    }

    public void setFolderIds(List<Long> folderIds) {
        this.folderIds = folderIds;
    }

    public List<String> getFolderPaths() {
        return folderPaths;
    }

    public void setFolderPaths(List<String> folderPaths) {
        this.folderPaths = folderPaths;
    }

    public List<MetadataSelectionDTO> getSelections() {
        return selections;
    }

    public void setSelections(List<MetadataSelectionDTO> selections) {
        this.selections = selections;
    }

    public EnhancedMetadataAssignmentDTO(Long metadataGroupId, String metadataGroupName, List<Long> documentIds, List<String> documentNames, List<Long> folderIds, List<String> folderPaths, List<MetadataSelectionDTO> selections) {
        this.metadataGroupId = metadataGroupId;
        this.metadataGroupName = metadataGroupName;
        this.documentIds = documentIds;
        this.documentNames = documentNames;
        this.folderIds = folderIds;
        this.folderPaths = folderPaths;
        this.selections = selections;
    }

    public EnhancedMetadataAssignmentDTO() {
    }

    @Override
    public String toString() {
        return "EnhancedMetadataAssignmentDTO{" +
                "metadataGroupId=" + metadataGroupId +
                ", metadataGroupName='" + metadataGroupName + '\'' +
                ", documentIds=" + documentIds +
                ", documentNames=" + documentNames +
                ", folderIds=" + folderIds +
                ", folderPaths=" + folderPaths +
                ", selections=" + selections +
                '}';
    }
}
