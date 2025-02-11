package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class Folder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private String localPath; // Local path field

    //@JsonIgnore
    @OneToMany(mappedBy = "parentFolder")
    @JsonManagedReference
    private List<Subfolder> subFolders = new ArrayList<>();

    @JsonManagedReference
    @OneToMany(mappedBy = "folder",fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<MetadataValue>metadataValues;





    public Folder(String name2, String description2, String localPath2) {

    }


}
