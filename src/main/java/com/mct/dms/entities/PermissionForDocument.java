package com.mct.dms.entities;

import org.hibernate.envers.Audited;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mct.dms.enumerator.Roles;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "permissions")
@Audited
public class PermissionForDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String modifiedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference
    @JoinColumn(name = "document_id", referencedColumnName = "id", nullable = false)
     @JsonIgnore
    private DocumentEntity document;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference
    @JoinColumn(name = "department_id", referencedColumnName = "id", nullable = true)
    @JsonIgnore
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = true)
    @JsonBackReference
    @JsonIgnore
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "roles", nullable = false)
    private Roles roles;

    @Column(name = "can_read", nullable = false)
    private Boolean canRead = false;

    @Column(name = "can_write", nullable = false)
    private Boolean canWrite = false;

    @Column(name = "can_edit", nullable = false)
    private Boolean canEdit = false;

    @Column(name = "can_download", nullable = false)
    private Boolean canDownload = false;

    @Column(name = "can_delete", nullable = false)
    private Boolean canDelete = false;


    @Column(name = "archived", nullable = false)
    @Audited
    private boolean archived = false; // New field to indicate if the permission is archived

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(String modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public DocumentEntity getDocument() {
        return document;
    }

    public void setDocument(DocumentEntity document) {
        this.document = document;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Roles getRoles() {
        return roles;
    }

    public void setRoles(Roles roles) {
        this.roles = roles;
    }

    public Boolean getCanRead() {
        return canRead;
    }

    public void setCanRead(Boolean canRead) {
        this.canRead = canRead;
    }

    public Boolean getCanWrite() {
        return canWrite;
    }

    public void setCanWrite(Boolean canWrite) {
        this.canWrite = canWrite;
    }

    public Boolean getCanEdit() {
        return canEdit;
    }

    public void setCanEdit(Boolean canEdit) {
        this.canEdit = canEdit;
    }

    public Boolean getCanDownload() {
        return canDownload;
    }

    public void setCanDownload(Boolean canDownload) {
        this.canDownload = canDownload;
    }

    public Boolean getCanDelete() {
        return canDelete;
    }

    public void setCanDelete(Boolean canDelete) {
        this.canDelete = canDelete;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public PermissionForDocument(Long id, String modifiedBy, DocumentEntity document, Department department, User user, Roles roles, Boolean canRead, Boolean canWrite, Boolean canEdit, Boolean canDownload, Boolean canDelete, boolean archived) {
        this.id = id;
        this.modifiedBy = modifiedBy;
        this.document = document;
        this.department = department;
        this.user = user;
        this.roles = roles;
        this.canRead = canRead;
        this.canWrite = canWrite;
        this.canEdit = canEdit;
        this.canDownload = canDownload;
        this.canDelete = canDelete;
        this.archived = archived;
    }

    public PermissionForDocument() {
    }

    @Override
    public String toString() {
        return "PermissionForDocument{" +
                "id=" + id +
                ", modifiedBy='" + modifiedBy + '\'' +
                ", document=" + document +
                ", department=" + department +
                ", user=" + user +
                ", roles=" + roles +
                ", canRead=" + canRead +
                ", canWrite=" + canWrite +
                ", canEdit=" + canEdit +
                ", canDownload=" + canDownload +
                ", canDelete=" + canDelete +
                ", archived=" + archived +
                '}';
    }
}