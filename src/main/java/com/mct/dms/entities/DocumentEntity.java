package com.mct.dms.entities;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mct.dms.controller.UserController;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="document", schema="dmsdb")
public class DocumentEntity {

    private static final Logger log = LoggerFactory.getLogger(DocumentEntity.class);

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String fileName;
    private String assignToDepartment;

    private String createdBy;
    private LocalDateTime createdDate;
    private String assignToOwner;
    private String keyword;
    private String comment;
    private String description;
    private double version;
    private String notifyUsers;

    public String getNotifyUsers() {
        return notifyUsers;
    }

    public void setNotifyUsers(String notifyUsers) {
        this.notifyUsers = notifyUsers;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public String getAssignToOwner() {
        return assignToOwner;
    }

    public void setAssignToOwner(String assignToOwner) {
        this.assignToOwner = assignToOwner;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getAssignToDepartment() {
        return assignToDepartment;
    }

    public void setAssignToDepartment(String assignToDepartment) {
        this.assignToDepartment = assignToDepartment;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getVersion() {
        return version;
    }

    public void setVersion(double version) {
        this.version = version;
    }



    public DocumentEntity(Long id, String fileName, String assignToDepartment, String createdBy, LocalDateTime createdDate, String notifyUsers, String assignToOwner, String keyword, String comment, String description, Long version) {
        this.id = id;
        this.fileName = fileName;
        this.assignToDepartment = assignToDepartment;
        this.createdBy = createdBy;
        this.createdDate = createdDate;
        this.notifyUsers = notifyUsers;
        this.assignToOwner = assignToOwner;
        this.keyword = keyword;
        this.comment = comment;
        this.description = description;
        this.version = version;
    }

    public DocumentEntity() {
    }

    @Override
    public String toString() {
        return "DocumentEntity{" +
                "id=" + id +
                ", fileName='" + fileName + '\'' +
                ", assignToDepartment='" + assignToDepartment + '\'' +
                ", createdBy='" + createdBy + '\'' +
                ", createdDate=" + createdDate +
                ", notifyUsers='" + notifyUsers + '\'' +
                ", assignToOwner='" + assignToOwner + '\'' +
                ", keyword='" + keyword + '\'' +
                ", comment='" + comment + '\'' +
                ", description='" + description + '\'' +
                ", version=" + version +
                '}';
    }


}
