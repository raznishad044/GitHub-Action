package com.mct.dms.entities;


import com.fasterxml.jackson.annotation.*;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Getter
@Setter
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")

public class MetadataLabel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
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
}
