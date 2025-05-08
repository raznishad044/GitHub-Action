package com.mct.dms.entities;


import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;

import java.util.List;

@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
@Entity

@Table(name = "metadata_group", uniqueConstraints = @UniqueConstraint(columnNames = "groupName"))
public class MetadataGroup{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String groupName;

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