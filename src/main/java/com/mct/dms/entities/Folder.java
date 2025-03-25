package com.mct.dms.entities;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;

@Entity
@JsonInclude(JsonInclude.Include.NON_NULL)
@AllArgsConstructor
@Table(name = "folder", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"name", "createdBy"})
})
public class Folder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Size(min = 2, max = 50, message = "Folder name  must be between 3 and 20 characters.")
    private String name;

    private String localPath; // Local path field

    private String createdBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private Date createDate;

    @ManyToOne
    @JsonBackReference
    @JoinColumn(name = "parent_folder_id", nullable = true)
    private Folder parentFolder; // Reference to parent folder

    @OneToMany(mappedBy = "parentFolder", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Folder> subfolders;

    @JsonManagedReference
    @OneToMany(mappedBy = "folder", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private List<MetadataValue> metadataValues;

    @OneToMany(mappedBy = "folder", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<DocumentEntity> documents;


    @Column(name = "archived", nullable = true)
    private boolean archived = false;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    public void removeDocument(DocumentEntity document) {
    }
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

    public String getLocalPath() {
        return localPath;
    }

    public void setLocalPath(String localPath) {
        this.localPath = localPath;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public Folder getParentFolder() {
        return parentFolder;
    }

    public void setParentFolder(Folder parentFolder) {
        this.parentFolder = parentFolder;
    }

    public List<Folder> getSubfolders() {
        return subfolders;
    }

    public void setSubfolders(List<Folder> subfolders) {
        this.subfolders = subfolders;
    }

    public List<MetadataValue> getMetadataValues() {
        return metadataValues;
    }

    public void setMetadataValues(List<MetadataValue> metadataValues) {
        this.metadataValues = metadataValues;
    }

    public List<DocumentEntity> getDocuments() {
        return documents;
    }

    public void setDocuments(List<DocumentEntity> documents) {
        this.documents = documents;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

//    public Folder(Long id, String name, String localPath, String createdBy, Date createDate, Folder parentFolder, List<Folder> subfolders, List<MetadataValue> metadataValues, List<DocumentEntity> documents, boolean archived, User user) {
//        this.id = id;
//        this.name = name;
//        this.localPath = localPath;
//        this.createdBy = createdBy;
//        this.createDate = createDate;
//        this.parentFolder = parentFolder;
//        this.subfolders = subfolders;
//        this.metadataValues = metadataValues;
//        this.documents = documents;
//        this.archived = archived;
//        this.user = user;
//    }

    public Folder() {
    }

    @Override
    public String toString() {
        return "Folder{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", localPath='" + localPath + '\'' +
                ", createdBy='" + createdBy + '\'' +
                ", createDate=" + createDate +
                ", parentFolder=" + parentFolder +
                ", subfolders=" + subfolders +
                ", metadataValues=" + metadataValues +
                ", documents=" + documents +
                ", archived=" + archived +
                ", user=" + user +
                '}';
    }
}
