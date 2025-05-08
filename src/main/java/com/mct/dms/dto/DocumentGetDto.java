package com.mct.dms.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import org.springframework.cglib.core.Local;


public class DocumentGetDto {
    private Long id;
    private String fileName;
    private List<Long> assignToDepartmentIds;
    private String createdBy;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdDate;
    private Long assignToOwnerId;
    private String keyword;
    private String description;
    @JsonSerialize(using = BigDecimalCustomDeserializer.class)
    private BigDecimal version;
    private String comment;
    private List<Long> notifyUser;
    private String filePath;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime modifiedDate;
    private Long folderId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime documentArchievedDate;
    private boolean isEncrypted;

    public DocumentGetDto(Long id, String fileName, List<Long> assignToDepartmentIds, String createdBy, LocalDateTime createdDate, Long assignToOwnerId, String keyword, String description, BigDecimal version, String comment, List<Long> notifyUser, String filePath, LocalDateTime modifiedDate, Long folderId, LocalDateTime documentArchievedDate, boolean isEncrypted) {
        this.id = id;
        this.fileName = fileName;
        this.assignToDepartmentIds = assignToDepartmentIds;
        this.createdBy = createdBy;
        this.createdDate = createdDate;
        this.assignToOwnerId = assignToOwnerId;
        this.keyword = keyword;
        this.description = description;
        this.version = version;
        this.comment = comment;
        this.notifyUser = notifyUser;
        this.filePath = filePath;
        this.modifiedDate = modifiedDate;
        this.folderId = folderId;
        this.documentArchievedDate = documentArchievedDate;
        this.isEncrypted = isEncrypted;
    }

    public boolean isEncrypted() {
        return isEncrypted;
    }

    public void setEncrypted(boolean encrypted) {
        isEncrypted = encrypted;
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

    public List<Long> getAssignToDepartmentIds() {
        return assignToDepartmentIds;
    }

    public void setAssignToDepartmentIds(List<Long> assignToDepartmentIds) {
        this.assignToDepartmentIds = assignToDepartmentIds;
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

    public Long getAssignToOwnerId() {
        return assignToOwnerId;
    }

    public void setAssignToOwnerId(Long assignToOwnerId) {
        this.assignToOwnerId = assignToOwnerId;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getVersion() {
        return version;
    }

    public void setVersion(BigDecimal version) {
        this.version = version;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public List<Long> getNotifyUser() {
        return notifyUser;
    }

    public void setNotifyUser(List<Long> notifyUser) {
        this.notifyUser = notifyUser;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public LocalDateTime getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(LocalDateTime modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Long getFolderId() {
        return folderId;
    }

    public void setFolderId(Long folderId) {
        this.folderId = folderId;
    }

    public LocalDateTime getDocumentArchievedDate() {
        return documentArchievedDate;
    }

    public void setDocumentArchievedDate(LocalDateTime documentArchievedDate) {
        this.documentArchievedDate = documentArchievedDate;
    }

    public DocumentGetDto(Long id, String fileName, List<Long> assignToDepartmentIds, String createdBy, LocalDateTime createdDate, Long assignToOwnerId, String keyword, String description, BigDecimal version, String comment, List<Long> notifyUser, String filePath, LocalDateTime modifiedDate, Long folderId, LocalDateTime documentArchievedDate) {
        this.id = id;
        this.fileName = fileName;
        this.assignToDepartmentIds = assignToDepartmentIds;
        this.createdBy = createdBy;
        this.createdDate = createdDate;
        this.assignToOwnerId = assignToOwnerId;
        this.keyword = keyword;
        this.description = description;
        this.version = version;
        this.comment = comment;
        this.notifyUser = notifyUser;
        this.filePath = filePath;
        this.modifiedDate = modifiedDate;
        this.folderId = folderId;
        this.documentArchievedDate = documentArchievedDate;
    }

    public DocumentGetDto() {
    }

    @Override
    public String toString() {
        return "DocumentGetDto{" +
                "id=" + id +
                ", fileName='" + fileName + '\'' +
                ", assignToDepartmentIds=" + assignToDepartmentIds +
                ", createdBy='" + createdBy + '\'' +
                ", createdDate=" + createdDate +
                ", assignToOwnerId=" + assignToOwnerId +
                ", keyword='" + keyword + '\'' +
                ", description='" + description + '\'' +
                ", version=" + version +
                ", comment='" + comment + '\'' +
                ", notifyUser=" + notifyUser +
                ", filePath='" + filePath + '\'' +
                ", modifiedDate=" + modifiedDate +
                ", folderId=" + folderId +
                ", documentArchievedDate=" + documentArchievedDate +
                ", isEncrypted=" + isEncrypted +
                '}';
    }
}






