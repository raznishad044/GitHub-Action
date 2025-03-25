package com.mct.dms.entities;


import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Size;

@Entity
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")

public class MetadataLabel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Size(min = 1, max = 20, message = "Label name  must be between 3 and 20 characters.")
    private String labelName;

    @ManyToOne
    @JoinColumn(name = "group_id")
    @JsonBackReference
    private MetadataGroup group;

    @OneToMany(mappedBy = "label", cascade = CascadeType.ALL, fetch = FetchType.LAZY,orphanRemoval = true ) // Change to LAZY
    @JsonManagedReference
    private List<MetadataValue> values;

    @OneToMany(mappedBy = "label", cascade = CascadeType.ALL, fetch = FetchType.LAZY,orphanRemoval = true ) // Change to LAZY
    private List<MetadataType> type;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLabelName() {
        return labelName;
    }

    public void setLabelName(String labelName) {
        this.labelName = labelName;
    }

    public MetadataGroup getGroup() {
        return group;
    }

    public void setGroup(MetadataGroup group) {
        this.group = group;
    }

    public List<MetadataValue> getValues() {
        return values;
    }

    public void setValues(List<MetadataValue> values) {
        this.values = values;
    }

    public List<MetadataType> getType() {
        return type;
    }

    public void setType(List<MetadataType> type) {
        this.type = type;
    }

    public MetadataLabel(Long id, String labelName, MetadataGroup group, List<MetadataValue> values, List<MetadataType> type) {
        this.id = id;
        this.labelName = labelName;
        this.group = group;
        this.values = values;
        this.type = type;
    }

    public MetadataLabel() {
    }

    @Override
    public String toString() {
        return "MetadataLabel{" +
                "id=" + id +
                ", labelName='" + labelName + '\'' +
                ", group=" + group +
                ", values=" + values +
                ", type=" + type +
                '}';
    }
}
