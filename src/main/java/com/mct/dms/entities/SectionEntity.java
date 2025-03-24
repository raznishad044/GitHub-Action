package com.mct.dms.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "section")
public class SectionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 50, message = "Title  must be between 3 and 50 characters.")
    private String title;

    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 50, message = "Heading  must be between 3 and 50 characters.")
    private String heading;

    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 100, message = "Description  must be between 3 and 100 characters.")
    private String description;

    @ManyToOne
    @JoinColumn(name = "form_id")  // Foreign key to Form entity
  //  @JsonBackReference
    private Form form;

    @OneToMany( mappedBy = "section")
  //  @JsonManagedReference
    private List<Field> fields;


    @OneToMany(mappedBy = "section")
    private List<Image> images;

    @OneToMany(mappedBy = "sectionEntity")
  //  @JsonManagedReference
    private List<TableEntity> tableEntities;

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

    public Form getForm() {
        return form;
    }

    public void setForm(Form form) {
        this.form = form;
    }

    public List<Field> getFields() {
        return fields;
    }

    public void setFields(List<Field> fields) {
        this.fields = fields;
    }

    public List<Image> getImages() {
        return images;
    }

    public void setImages(List<Image> images) {
        this.images = images;
    }

    public List<TableEntity> getTableEntities() {
        return tableEntities;
    }

    public void setTableEntities(List<TableEntity> tableEntities) {
        this.tableEntities = tableEntities;
    }

    public SectionEntity(Long id, String title, String heading, String description, Form form, List<Field> fields, List<Image> images, List<TableEntity> tableEntities) {
        this.id = id;
        this.title = title;
        this.heading = heading;
        this.description = description;
        this.form = form;
        this.fields = fields != null ? fields : new ArrayList<>();
        this.images = images != null ? images : new ArrayList<>();
        this.tableEntities = tableEntities != null ? tableEntities : new ArrayList<>();
    }

    public SectionEntity() {
        this.fields = new ArrayList<>();
        this.images = new ArrayList<>();
        this.tableEntities = new ArrayList<>();
    }


//    public SectionEntity() {
//    }

    @Override
    public String toString() {
        return "SectionEntity{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", heading='" + heading + '\'' +
                ", description='" + description + '\'' +
                ", form=" + form +
                ", fields=" + fields +
                ", images=" + images +
                ", tableEntities=" + tableEntities +
                '}';
    }
}
