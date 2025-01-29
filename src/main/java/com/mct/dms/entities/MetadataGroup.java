package com.mct.dms.entities;


import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class MetadataGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String groupName;
    private String description;
    @OneToMany(mappedBy = "group", cascade = CascadeType.ALL)
    private List<MetadataLabel> labels =new ArrayList<>();



}
