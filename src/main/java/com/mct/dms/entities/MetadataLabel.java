package com.mct.dms.entities;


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
    @ManyToOne
    @JoinColumn(name = "group_id")
    private MetadataGroup group;
    @OneToMany(mappedBy = "label", cascade = CascadeType.ALL)
    private List<MetadataValue> values = new ArrayList<>();
}
