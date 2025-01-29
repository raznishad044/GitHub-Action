package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

import lombok.*;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Setter
@Getter
public class FolderSubPermission {

    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;
    private String permission;
//    private String extra;

    @ManyToOne
    @JsonBackReference
    @JoinColumn(name = "folder_id", nullable = true)
    private Folder folder;


    @ManyToOne
    @JoinColumn(name = "subfolder_id", nullable = true)
    private Subfolder subfolder;


//    public void setSubfolder(Subfolder folder) {
//    }
}
