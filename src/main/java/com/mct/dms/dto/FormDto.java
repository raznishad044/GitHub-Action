package com.mct.dms.dto;

import java.util.List;


public class FormDto {

    private Long id;
    private String formName;
    private String uuid;
    private List<SectionDto> sections;
    private String description;
    private String formLink;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFormName() {
        return formName;
    }

    public void setFormName(String formName) {
        this.formName = formName;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public List<SectionDto> getSections() {
        return sections;
    }

    public void setSections(List<SectionDto> sections) {
        this.sections = sections;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFormLink() {
        return formLink;
    }

    public void setFormLink(String formLink) {
        this.formLink = formLink;
    }

    @Override
    public String toString() {
        return "FormDto{" +
                "id=" + id +
                ", formName='" + formName + '\'' +
                ", uuid='" + uuid + '\'' +
                ", sections=" + sections +
                ", description='" + description + '\'' +
                ", formLink='" + formLink + '\'' +
                '}';
    }

    public FormDto(Long id, String formName, String uuid, List<SectionDto> sections, String description, String formLink) {
        this.id = id;
        this.formName = formName;
        this.uuid = uuid;
        this.sections = sections;
        this.description = description;
        this.formLink = formLink;
    }

    public FormDto() {
    }
}
