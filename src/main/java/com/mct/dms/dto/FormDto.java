package com.mct.dms.dto;

import jakarta.persistence.Column;
import jakarta.persistence.Lob;

import java.util.List;


public class FormDto {

    private Long id;
    private String formName;
    private String uuid;
    private List<SectionDto> sections;
    private String description;
    private String formLink;

    private String digitalSignature;

    private String signedContent;

    public String getSignedContent() {
        return signedContent;
    }

    public void setSignedContent(String signedContent) {
        this.signedContent = signedContent;
    }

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
    public String getDigitalSignature() {
        return digitalSignature;
    }

    public void setDigitalSignature(String digitalSignature) {
        this.digitalSignature = digitalSignature;
    }

    public FormDto() {
    }

    public FormDto(Long id, String formName, String uuid, List<SectionDto> sections, String description, String formLink, String digitalSignature, String signedContent) {
        this.id = id;
        this.formName = formName;
        this.uuid = uuid;
        this.sections = sections;
        this.description = description;
        this.formLink = formLink;
        this.digitalSignature = digitalSignature;
        this.signedContent = signedContent;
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
                ", digitalSignature='" + digitalSignature + '\'' +
                ", signedContent='" + signedContent + '\'' +
                '}';
    }
}
