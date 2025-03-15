package com.mct.dms.dto;

import java.util.List;


public class MetadataGroup2DTO {

    private Long id;
    private String groupName;
    private String description;
    private List<MetadataLabel2DTO> labels;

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

    public List<MetadataLabel2DTO> getLabels() {
        return labels;
    }

    public void setLabels(List<MetadataLabel2DTO> labels) {
        this.labels = labels;
    }

    public MetadataGroup2DTO(Long id, String groupName, String description, List<MetadataLabel2DTO> labels) {
        this.id = id;
        this.groupName = groupName;
        this.description = description;
        this.labels = labels;
    }

    public MetadataGroup2DTO() {
    }

    @Override
    public String toString() {
        return "MetadataGroup2DTO{" +
                "id=" + id +
                ", groupName='" + groupName + '\'' +
                ", description='" + description + '\'' +
                ", labels=" + labels +
                '}';
    }
}
