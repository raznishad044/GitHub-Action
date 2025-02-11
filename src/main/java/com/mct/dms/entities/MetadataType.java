package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;


@AllArgsConstructor
@Setter
@Getter
@NoArgsConstructor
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
}

