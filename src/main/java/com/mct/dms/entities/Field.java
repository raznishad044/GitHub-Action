package com.mct.dms.entities;

import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "field")
public class Field {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Size(min = 3, max = 100, message = "Question  must be between 3 and 20 characters.")
    private String question;  // Name of the field


    private String type;  // Field type (textbox, radio, checkbox)


    @ElementCollection
    @CollectionTable(name = "field_options", joinColumns = @JoinColumn(name = "field_id"))
    @Column(name = "option_value")

    @Size(min = 3, max = 100, message = "Options  must be between 3 and 20 characters.")
    private List<String> options; // Handles multiple options for a field

    @ManyToOne
    @JoinColumn(name = "section_id")
    private SectionEntity section;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public SectionEntity getSection() {
        return section;
    }

    public void setSection(SectionEntity section) {
        this.section = section;
    }

    public Field(Long id, String question, String type, List<String> options, SectionEntity section) {
        this.id = id;
        this.question = question;
        this.type = type;
        this.options = options;
        this.section = section;
    }

    public Field() {
    }

    @Override
    public String toString() {
        return "Field{" +
                "id=" + id +
                ", question='" + question + '\'' +
                ", type='" + type + '\'' +
                ", options=" + options +
                ", section=" + section +
                '}';
    }
}
