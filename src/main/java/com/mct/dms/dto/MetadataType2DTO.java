package com.mct.dms.dto;


import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mct.dms.entities.MetadataType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MetadataType2DTO {

    private Long id;
    private MetadataType.TypeEnum type;

    @JsonCreator
    public MetadataType2DTO(@JsonProperty("type") String type) {
        if (type != null) {
            this.type = MetadataType.TypeEnum.valueOf(type.toUpperCase());
        }
    }


}
