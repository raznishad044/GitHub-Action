package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Data
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Subfolder {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String description;
    private String localPath;  // Local path field


    @JsonBackReference
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "parent_folder_id")
    private Folder parentFolder; // Parent folder

    @OneToMany(mappedBy = "subfolder", cascade = CascadeType.ALL)
    private List<FolderSubPermission> permissions ;


}
