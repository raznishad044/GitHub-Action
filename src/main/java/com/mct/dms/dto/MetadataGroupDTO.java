package com.mct.dms.dto;

import java.util.List;



public class MetadataGroupDTO {
    private Long id;

    private String groupName;
    private String description;
    private List<MetadataLabelDTO> labels;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<MetadataLabelDTO> getLabels() {
        return labels;
    }

    public void setLabels(List<MetadataLabelDTO> labels) {
        this.labels = labels;
    }

    public MetadataGroupDTO() {
    }

    public MetadataGroupDTO(Long id, String groupName, String description, List<MetadataLabelDTO> labels) {
        this.id = id;
        this.groupName = groupName;
        this.description = description;
        this.labels = labels;
    }

    @Override
    public String toString() {
        return "MetadataGroupDTO{" +
                "id=" + id +
                ", groupName='" + groupName + '\'' +
                ", description='" + description + '\'' +
                ", labels=" + labels +
                '}';
    }
}
