package com.mct.dms.entities;


import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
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
public class MetadataLabel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String labelName;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "group_id")
    private MetadataGroup group;

    @JsonManagedReference
    @OneToMany(mappedBy = "label", cascade = CascadeType.ALL)
    private List<MetadataValue> values = new ArrayList<>();
}

