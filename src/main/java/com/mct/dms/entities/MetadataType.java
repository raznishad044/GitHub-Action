package com.mct.dms.entities;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;



@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
@Entity
public class MetadataType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TypeEnum type;

    private String typeAsString;

    @ManyToOne
    @JoinColumn(name = "label_id")
    @JsonBackReference
    private MetadataLabel label;

    @OneToMany(mappedBy = "type", cascade = CascadeType.ALL, fetch = FetchType.LAZY) // Change to LAZY
    private List<MetadataValue> value;

    public enum TypeEnum {
        EMAIL, INTEGER, TEXT, DATE, STRING, URL
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TypeEnum getType() {
        return type;
    }

    public void setType(TypeEnum type) {
        this.type = type;
    }

    public String getTypeAsString() {
        return typeAsString;
    }

    public void setTypeAsString(String typeAsString) {
        this.typeAsString = typeAsString;
    }

    public MetadataLabel getLabel() {
        return label;
    }

    public void setLabel(MetadataLabel label) {
        this.label = label;
    }

    public List<MetadataValue> getValue() {
        return value;
    }

    public void setValue(List<MetadataValue> value) {
        this.value = value;
    }

    public MetadataType(Long id, TypeEnum type, String typeAsString, MetadataLabel label, List<MetadataValue> value) {
        this.id = id;
        this.type = type;
        this.typeAsString = typeAsString;
        this.label = label;
        this.value = value;
    }

    public MetadataType() {
    }

    @Override
    public String toString() {
        return "MetadataType{" +
                "id=" + id +
                ", type=" + type +
                ", typeAsString='" + typeAsString + '\'' +
                ", label=" + label +
                ", value=" + value +
                '}';
    }
}

