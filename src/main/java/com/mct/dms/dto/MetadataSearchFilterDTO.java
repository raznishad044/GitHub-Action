package com.mct.dms.dto;


public class MetadataSearchFilterDTO {
    private String labelName;
    private String value;
    private String type;

    public String getLabelName() {
        return labelName;
    }

    public void setLabelName(String labelName) {
        this.labelName = labelName;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public MetadataSearchFilterDTO(String labelName, String value, String type) {
        this.labelName = labelName;
        this.value = value;
        this.type = type;
    }

    public MetadataSearchFilterDTO() {
    }

    @Override
    public String toString() {
        return "MetadataSearchFilterDTO{" +
                "labelName='" + labelName + '\'' +
                ", value='" + value + '\'' +
                ", type='" + type + '\'' +
                '}';
    }
}