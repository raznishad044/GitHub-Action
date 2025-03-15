package com.mct.dms.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mct.dms.entities.MetadataType;



public class MetadataTypeDTO {
    private Long id;

    private MetadataType.TypeEnum type;

    @JsonCreator
    public MetadataTypeDTO(@JsonProperty("type") String type) {
        this.type = MetadataType.TypeEnum.valueOf(type.toUpperCase());
    }

    @JsonProperty("type")
    public String setTypeFromString(String typeStr) {
        if (typeStr != null) {
            try {
                this.type = MetadataType.TypeEnum.valueOf(typeStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid metadata type: " + typeStr);
            }
        }
        return typeStr;
    }


    public void setLabelId(Long id) {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public MetadataType.TypeEnum getType() {
        return type;
    }

    public void setType(MetadataType.TypeEnum type) {
        this.type = type;
    }

    public MetadataTypeDTO(Long id, MetadataType.TypeEnum type) {
        this.id = id;
        this.type = type;
    }

    public MetadataTypeDTO() {
    }

    @Override
    public String toString() {
        return "MetadataTypeDTO{" +
                "id=" + id +
                ", type=" + type +
                '}';
    }
}

