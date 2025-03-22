package com.mct.dms.services;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;


public class FolderGetDto {

    private Long folderId;
    private String folderName;
    private String folderPath;
    private List<SubfolderDto> subfolders;
    private List<DocumentFolderDto> documents;

    public Long getFolderId() {
        return folderId;
    }

    public void setFolderId(Long folderId) {
        this.folderId = folderId;
    }

    public String getFolderName() {
        return folderName;
    }

    public void setFolderName(String folderName) {
        this.folderName = folderName;
    }

    public String getFolderPath() {
        return folderPath;
    }

    public void setFolderPath(String folderPath) {
        this.folderPath = folderPath;
    }

    public List<SubfolderDto> getSubfolders() {
        return subfolders;
    }

    public void setSubfolders(List<SubfolderDto> subfolders) {
        this.subfolders = subfolders;
    }

    public List<DocumentFolderDto> getDocuments() {
        return documents;
    }

    public void setDocuments(List<DocumentFolderDto> documents) {
        this.documents = documents;
    }

    public FolderGetDto(Long folderId, String folderName, String folderPath, List<SubfolderDto> subfolders, List<DocumentFolderDto> documents) {
        this.folderId = folderId;
        this.folderName = folderName;
        this.folderPath = folderPath;
        this.subfolders = subfolders;
        this.documents = documents;
    }

    public FolderGetDto() {
    }

    @Override
    public String toString() {
        return "FolderGetDto{" +
                "folderId=" + folderId +
                ", folderName='" + folderName + '\'' +
                ", folderPath='" + folderPath + '\'' +
                ", subfolders=" + subfolders +
                ", documents=" + documents +
                '}';
    }


    public static class SubfolderDto {
        private Long id;
        private String name;
        private String localPath;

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

        public SubfolderDto(Long id, String name, String localPath) {
            this.id = id;
            this.name = name;
            this.localPath = localPath;
        }

        @Override
        public String toString() {
            return "SubfolderDto{" +
                    "id=" + id +
                    ", name='" + name + '\'' +
                    ", localPath='" + localPath + '\'' +
                    '}';
        }
    }


    public static class DocumentFolderDto {
        private Long id;
        private String fileName;
        private String filePath;
        private String createdBy;
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
        private Date createdDate;
        @JsonSerialize(using = BigDecimalCustomDeserializer.class)
        private BigDecimal version;
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        //  @JsonIgnore
        private Date modifiedDate;
        private String keyword;
        private String description;
        private String comment;
        private boolean isEncrypted;

        // Getters and Setters
        public boolean isEncrypted() {
            return isEncrypted;
        }

        public void setEncrypted(boolean isEncrypted) {
            this.isEncrypted = isEncrypted;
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

        public String getFilePath() {
            return filePath;
        }

        public void setFilePath(String filePath) {
            this.filePath = filePath;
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

        public BigDecimal getVersion() {
            return version;
        }

        public void setVersion(BigDecimal version) {
            this.version = version;
        }

        public Date getModifiedDate() {
            return modifiedDate;
        }

        public void setModifiedDate(Date modifiedDate) {
            this.modifiedDate = modifiedDate;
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

        public String getComment() {
            return comment;
        }

        public void setComment(String comment) {
            this.comment = comment;
        }

        public DocumentFolderDto(Long id, String fileName, String filePath, String createdBy, Date createdDate, BigDecimal version, Date modifiedDate, String keyword, String description, String comment, boolean isEncrypted) {
            this.id = id;
            this.fileName = fileName;
            this.filePath = filePath;
            this.createdBy = createdBy;
            this.createdDate = createdDate;
            this.version = version;
            this.modifiedDate = modifiedDate;
            this.keyword = keyword;
            this.description = description;
            this.comment = comment;
            this.isEncrypted = isEncrypted;
        }

        public DocumentFolderDto() {
        }

        @Override
        public String toString() {
            return "DocumentFolderDto{" +
                    "id=" + id +
                    ", fileName='" + fileName + '\'' +
                    ", filePath='" + filePath + '\'' +
                    ", createdBy='" + createdBy + '\'' +
                    ", createdDate=" + createdDate +
                    ", version=" + version +
                    ", modifiedDate=" + modifiedDate +
                    ", keyword='" + keyword + '\'' +
                    ", description='" + description + '\'' +
                    ", comment='" + comment + '\'' +
                    ", isEncrypted=" + isEncrypted +
                    '}';
        }
    }
}