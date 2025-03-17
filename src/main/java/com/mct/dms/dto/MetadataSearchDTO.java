package com.mct.dms.dto;

import java.util.List;


public class MetadataSearchDTO {
    private List<MetadataSearchFilterDTO> filters;

    public List<MetadataSearchFilterDTO> getFilters() {
        return filters;
    }

    public void setFilters(List<MetadataSearchFilterDTO> filters) {
        this.filters = filters;
    }

    public MetadataSearchDTO(List<MetadataSearchFilterDTO> filters) {
        this.filters = filters;
    }

    public MetadataSearchDTO() {
    }

    @Override
    public String toString() {
        return "MetadataSearchDTO{" +
                "filters=" + filters +
                '}';
    }
}
