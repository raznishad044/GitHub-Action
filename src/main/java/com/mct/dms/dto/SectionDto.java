package com.mct.dms.dto;

import java.util.List;


public class SectionDto {

    private Long id;
    private String title;
    private String heading;
    private String description;
    private List<FieldDto> fields;
    private List<ImageDto> images;
    private List<TableEntityDto> tableEntities;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getHeading() {
        return heading;
    }

    public void setHeading(String heading) {
        this.heading = heading;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<FieldDto> getFields() {
        return fields;
    }

    public void setFields(List<FieldDto> fields) {
        this.fields = fields;
    }

    public List<ImageDto> getImages() {
        return images;
    }

    public void setImages(List<ImageDto> images) {
        this.images = images;
    }

    public List<TableEntityDto> getTableEntities() {
        return tableEntities;
    }

    public void setTableEntities(List<TableEntityDto> tableEntities) {
        this.tableEntities = tableEntities;
    }

    @Override
    public String toString() {
        return "SectionDto{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", heading='" + heading + '\'' +
                ", description='" + description + '\'' +
                ", fields=" + fields +
                ", images=" + images +
                ", tableEntities=" + tableEntities +
                '}';
    }

    public SectionDto() {
    }

    public SectionDto(Long id, String title, String heading, String description, List<FieldDto> fields, List<ImageDto> images, List<TableEntityDto> tableEntities) {
        this.id = id;
        this.title = title;
        this.heading = heading;
        this.description = description;
        this.fields = fields;
        this.images = images;
        this.tableEntities = tableEntities;
    }
}
