package com.mct.dms.dto;


import lombok.*;


public class MetadataValueDTO {

    private Long id;
    private String value;
    private String labelName;
    private String groupName;

    // Constructor for custom mapping (if needed)
    public MetadataValueDTO(Long id, String value) {
        this.id = id;
        this.value = value;
    }

    public MetadataValueDTO(Long id, String value, String s, String s1) {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getLabelName() {
        return labelName;
    }

    public void setLabelName(String labelName) {
        this.labelName = labelName;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public MetadataValueDTO() {
    }

    @Override
    public String toString() {
        return "MetadataValueDTO{" +
                "id=" + id +
                ", value='" + value + '\'' +
                ", labelName='" + labelName + '\'' +
                ", groupName='" + groupName + '\'' +
                '}';
    }
}

