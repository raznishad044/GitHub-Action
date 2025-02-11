package com.mct.dms.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mct.dms.entities.MetadataType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Setter
@AllArgsConstructor
@Getter
@NoArgsConstructor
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
}

