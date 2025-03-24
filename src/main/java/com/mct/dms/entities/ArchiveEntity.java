package com.mct.dms.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
public class ArchiveEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 100, message = "name  must be between 3 and 100 characters.")
    private String name;

    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 100, message = "description  must be between 3 and 100 characters.")
    private String description;

    private String localPath;
    private String type; // "Folder" or "Subfolder"
    private Long parentFolderId;


    private boolean isRestored = false;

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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getParentFolderId() {
        return parentFolderId;
    }

    public void setParentFolderId(Long parentFolderId) {
        this.parentFolderId = parentFolderId;
    }

    public boolean isRestored() {
        return isRestored;
    }

    public void setRestored(boolean isRestored) {
        this.isRestored = isRestored;
    }

    public ArchiveEntity(String name, String description, String localPath, String type, Long parentFolderId,
                         boolean isRestored) {
        super();

        this.name = name;
        this.description = description;
        this.localPath = localPath;
        this.type = type;
        this.parentFolderId = parentFolderId;
        this.isRestored = isRestored;
    }

    public ArchiveEntity() {
    }

}