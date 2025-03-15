package com.mct.dms.dto;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mct.dms.entities.MetadataType;


public class MetadataType2DTO {

    private Long id;
    private MetadataType.TypeEnum type;

    @JsonCreator
    public MetadataType2DTO(@JsonProperty("type") String type) {
        if (type != null) {
            this.type = MetadataType.TypeEnum.valueOf(type.toUpperCase());
        }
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

    public MetadataType2DTO(Long id, MetadataType.TypeEnum type) {
        this.id = id;
        this.type = type;
    }

    @Override
    public String toString() {
        return "MetadataType2DTO{" +
                "id=" + id +
                ", type=" + type +
                '}';
    }

    public MetadataType2DTO() {
    }
}
