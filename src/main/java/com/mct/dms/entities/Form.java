package com.mct.dms.entities;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "form", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"formName", "createdBy"})
})
public class Form {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Size(min = 3, max = 30, message = "Form name must be between 3 and 30 characters.")
    private String formName;

    @Column(unique = true)
    private String uuid;

    @Column(unique = true)
    private String formLink;


    @Size(min = 3, max = 500, message = "Description must be between 3 and 100 characters.")
    private String description;

    @OneToMany(mappedBy = "form")
    private List<SectionEntity> sections = new ArrayList<>();

    public void setUuid() {
        if (uuid == null) {
            uuid = UUID.randomUUID().toString();
        }
    }

    private String createdBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private Date createDate;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    @Size(min = 3, max = 15, message = "Signature  must be between 3 and 15 characters.")
    private String signedContent;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String digitalSignature;

    public String getDigitalSignature() {
        return digitalSignature;
    }

    public String getSignedContent() {
        return signedContent;
    }

    public void setSignedContent(String signedContent) {
        this.signedContent = signedContent;
    }

    public void setDigitalSignature(String digitalSignature) {
        this.digitalSignature = digitalSignature;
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

    public String getFormLink() {
        return formLink;
    }

    public void setFormLink(String formLink) {
        this.formLink = formLink;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<SectionEntity> getSections() {
        return sections;
    }

    public void setSections(List<SectionEntity> sections) {
        this.sections = sections;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public Form() {
    }

    @Override
    public String toString() {
        return "Form{" +
                "id=" + id +
                ", formName='" + formName + '\'' +
                ", uuid='" + uuid + '\'' +
                ", formLink='" + formLink + '\'' +
                ", description='" + description + '\'' +
                ", sections=" + sections +
                ", createdBy='" + createdBy + '\'' +
                ", createDate=" + createDate +
                ", signedContent='" + signedContent + '\'' +
                '}';
    }

    public Form(Long id, String formName, String uuid, String formLink, String description, List<SectionEntity> sections, String createdBy, Date createDate, String signedContent, String digitalSignature) {
        this.id = id;
        this.formName = formName;
        this.uuid = uuid;
        this.formLink = formLink;
        this.description = description;
        this.sections = sections;
        this.createdBy = createdBy;
        this.createDate = createDate;
        this.signedContent = signedContent;
        this.digitalSignature = digitalSignature;
    }
}