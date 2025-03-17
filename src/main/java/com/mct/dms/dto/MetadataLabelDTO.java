package com.mct.dms.dto;


import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class MetadataLabelDTO {

    private Long id;

    private String labelName;
    private List<MetadataValueDTO> values;
    private List<MetadataTypeDTO> type;
    List<MetadataType2DTO> type2DTOS;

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

    public List<MetadataValueDTO> getValues() {
        return values;
    }

    public void setValues(List<MetadataValueDTO> values) {
        this.values = values;
    }

    public List<MetadataTypeDTO> getType() {
        return type;
    }

    public void setType(List<MetadataTypeDTO> type) {
        this.type = type;
    }

    public List<MetadataType2DTO> getType2DTOS() {
        return type2DTOS;
    }

    public void setType2DTOS(List<MetadataType2DTO> type2DTOS) {
        this.type2DTOS = type2DTOS;
    }

    public MetadataLabelDTO(Long id, String labelName, List<MetadataValueDTO> values, List<MetadataTypeDTO> type, List<MetadataType2DTO> type2DTOS) {
        this.id = id;
        this.labelName = labelName;
        this.values = values;
        this.type = type;
        this.type2DTOS = type2DTOS;
    }

    public MetadataLabelDTO() {
    }

    @Override
    public String toString() {
        return "MetadataLabelDTO{" +
                "id=" + id +
                ", labelName='" + labelName + '\'' +
                ", values=" + values +
                ", type=" + type +
                ", type2DTOS=" + type2DTOS +
                '}';
    }
}
