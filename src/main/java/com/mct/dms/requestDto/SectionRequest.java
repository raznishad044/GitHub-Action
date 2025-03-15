package com.mct.dms.requestDto;

import java.util.List;

import lombok.*;

public class SectionRequest {

    private String title;
    private String heading;
    private String description;
    private List<ImageRequest> images;
    private List<FieldRequest> fields;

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

    public List<ImageRequest> getImages() {
        return images;
    }

    public void setImages(List<ImageRequest> images) {
        this.images = images;
    }

    public List<FieldRequest> getFields() {
        return fields;
    }

    public void setFields(List<FieldRequest> fields) {
        this.fields = fields;
    }

    public SectionRequest(String title, String heading, String description, List<ImageRequest> images, List<FieldRequest> fields) {
        this.title = title;
        this.heading = heading;
        this.description = description;
        this.images = images;
        this.fields = fields;
    }

    public SectionRequest() {
    }
}
