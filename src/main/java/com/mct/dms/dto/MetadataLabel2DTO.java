package com.mct.dms.dto;


import java.util.List;


public class MetadataLabel2DTO {


    private Long id;
    private String labelName;
    private List<String> type; // Changed to List<String> instead of List<MetadataTypeDTO>

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLabelName() {
        return labelName;
    }

    public void setLabelName(String labelName) {
        this.labelName = labelName;
    }

    public List<String> getType() {
        return type;
    }

    public void setType(List<String> type) {
        this.type = type;
    }

    public MetadataLabel2DTO(Long id, String labelName, List<String> type) {
        this.id = id;
        this.labelName = labelName;
        this.type = type;
    }

    public MetadataLabel2DTO() {
    }

    @Override
    public String toString() {
        return "MetadataLabel2DTO{" +
                "id=" + id +
                ", labelName='" + labelName + '\'' +
                ", type=" + type +
                '}';
    }
}
