package com.mct.dms.dto;

import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import jakarta.validation.constraints.NotNull;

public class DocumentRequestDto {

    private Long id;

    private String fileName;

    // List of department IDs
    private List<Long> assignToDepartmentIds;

    private String createdBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdDate;

    // Owner user ID
    @NotNull(message = "assignToOwnerId cannot be null")
    private Long assignToOwnerId;

    private String keyword;

    private String comment;

    private String description;

    @JsonSerialize(using = BigDecimalCustomDeserializer.class)
    private BigDecimal version;

    // List of user IDs for notifications
    private List<Long> notifyUsers;

    // For storing file as a Base64 encoded string
    private String fileData;

    private List<String> departmentRoles; // Roles for each department
    private List<String> notifiedUserRoles; // Roles for each notified user

    private Long folderId;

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

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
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

    public BigDecimal getVersion() {
        return version;
    }

    public void setVersion(BigDecimal version) {
        this.version = version;
    }

    public List<Long> getNotifyUsers() {
        return notifyUsers;
    }

    public void setNotifyUsers(List<Long> notifyUsers) {
        this.notifyUsers = notifyUsers;
    }

    public String getFileData() {
        return fileData;
    }

    public void setFileData(String fileData) {
        this.fileData = fileData;
    }

    public List<String> getDepartmentRoles() {
        return departmentRoles;
    }

    public void setDepartmentRoles(List<String> departmentRoles) {
        this.departmentRoles = departmentRoles;
    }

    public List<String> getNotifiedUserRoles() {
        return notifiedUserRoles;
    }

    public void setNotifiedUserRoles(List<String> notifiedUserRoles) {
        this.notifiedUserRoles = notifiedUserRoles;
    }

    public Long getFolderId() {
        return folderId;
    }

    public void setFolderId(Long folderId) {
        this.folderId = folderId;
    }

    public DocumentRequestDto(Long id, String fileName, List<Long> assignToDepartmentIds, String createdBy, Date createdDate, Long assignToOwnerId, String keyword, String comment, String description, BigDecimal version, List<Long> notifyUsers, String fileData, List<String> departmentRoles, List<String> notifiedUserRoles, Long folderId) {
        this.id = id;
        this.fileName = fileName;
        this.assignToDepartmentIds = assignToDepartmentIds;
        this.createdBy = createdBy;
        this.createdDate = createdDate;
        this.assignToOwnerId = assignToOwnerId;
        this.keyword = keyword;
        this.comment = comment;
        this.description = description;
        this.version = version;
        this.notifyUsers = notifyUsers;
        this.fileData = fileData;
        this.departmentRoles = departmentRoles;
        this.notifiedUserRoles = notifiedUserRoles;
        this.folderId = folderId;
    }

    public DocumentRequestDto() {
    }

    @Override
    public String toString() {
        return "DocumentRequestDto{" +
                "id=" + id +
                ", fileName='" + fileName + '\'' +
                ", assignToDepartmentIds=" + assignToDepartmentIds +
                ", createdBy='" + createdBy + '\'' +
                ", createdDate=" + createdDate +
                ", assignToOwnerId=" + assignToOwnerId +
                ", keyword='" + keyword + '\'' +
                ", comment='" + comment + '\'' +
                ", description='" + description + '\'' +
                ", version=" + version +
                ", notifyUsers=" + notifyUsers +
                ", fileData='" + fileData + '\'' +
                ", departmentRoles=" + departmentRoles +
                ", notifiedUserRoles=" + notifiedUserRoles +
                ", folderId=" + folderId +
                '}';
    }

    public void setFilePath(String filePath) {
    }
}
