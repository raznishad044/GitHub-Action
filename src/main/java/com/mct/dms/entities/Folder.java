package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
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



<<<<<<< HEAD
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime createDate;

=======
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocalPath() {
        return localPath;
    }

    public void setLocalPath(String localPath) {
        this.localPath = localPath;
    }

    public List<Subfolder> getSubFolders() {
        return subFolders;
    }

    public void setSubFolders(List<Subfolder> subFolders) {
        this.subFolders = subFolders;
    }

    public Folder(Long id, String name, String description, String localPath,
                  List<Subfolder> subFolders) {
        super();
        this.id = id;
        this.name = name;
        this.description = description;
        this.localPath = localPath;

        this.subFolders = subFolders;
    }

    public Folder() {
    }

    public Folder(String name2, String description2, String localPath2) {
        // TODO Auto-generated constructor stub
    }
>>>>>>> 68d212d9fb547c364032ac6a42cfc73f62f5d798


}
