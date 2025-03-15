package com.mct.dms.dto;

import java.util.List;


public class MetadataSelectionDTO {
    private String labelName;
    private List<String> values;
    private String type;

    public String getLabelName() {
        return labelName;
    }

    public void setLabelName(String labelName) {
        this.labelName = labelName;
    }

    public List<String> getValues() {
        return values;
    }

    public void setValues(List<String> values) {
        this.values = values;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public MetadataSelectionDTO() {
    }

    public MetadataSelectionDTO(String labelName, List<String> values, String type) {
        this.labelName = labelName;
        this.values = values;
        this.type = type;
    }
}