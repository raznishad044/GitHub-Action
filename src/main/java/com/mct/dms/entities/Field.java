package com.mct.dms.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

@Entity
@Table(name = "field")
public class Field {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 20, message = "Question  must be between 3 and 20 characters.")
    private String question;  // Name of the field

    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    private String type;  // Field type (textbox, radio, checkbox)


    @ElementCollection
    @CollectionTable(name = "field_options", joinColumns = @JoinColumn(name = "field_id"))
    @Column(name = "option_value")
    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 20, message = "Options  must be between 3 and 20 characters.")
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
