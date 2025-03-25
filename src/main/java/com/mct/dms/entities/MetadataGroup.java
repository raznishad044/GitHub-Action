package com.mct.dms.entities;


import java.util.List;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
@Entity
public class MetadataGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(min = 2, max = 20, message = "Group name  must be between 3 and 20 characters.")
    private String groupName;


    @Size(min = 3, max = 500, message = "Description  must be between 3 and 500 characters.")
    private String description;

    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL, fetch = FetchType.LAZY,orphanRemoval = true) // Change to LAZY
    @JsonManagedReference
    private List<MetadataLabel> labels;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<MetadataLabel> getLabels() {
        return labels;
    }

    public void setLabels(List<MetadataLabel> labels) {
        this.labels = labels;
    }

    public MetadataGroup() {
    }

    public MetadataGroup(Long id, String groupName, String description, List<MetadataLabel> labels) {
        this.id = id;
        this.groupName = groupName;
        this.description = description;
        this.labels = labels;
    }
}