package com.mct.dms.dto;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
public class FolderDto {
    

    private Long folderId;
    private String folderName;
    private String folderPath;
    private String createdBy;
    private List<SubfolderDto> subfolders;
    private List<DocumentFolderDto> documents;

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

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

    public FolderDto(Long folderId, String folderName, String folderPath, String createdBy, List<SubfolderDto> subfolders, List<DocumentFolderDto> documents) {
        this.folderId = folderId;
        this.folderName = folderName;
        this.folderPath = folderPath;
        this.createdBy = createdBy;
        this.subfolders = subfolders;
        this.documents = documents;
    }

    @Override
    public String toString() {
        return "FolderDto{" +
                "folderId=" + folderId +
                ", folderName='" + folderName + '\'' +
                ", folderPath='" + folderPath + '\'' +
                ", createdBy='" + createdBy + '\'' +
                ", subfolders=" + subfolders +
                ", documents=" + documents +
                '}';
    }

    public FolderDto() {
    }




    public static class SubfolderDto {
        private Long id;
        private String name;
        private String localPath;
        private String createdBy;

        public String getCreatedBy() {
            return createdBy;
        }

        public void setCreatedBy(String createdBy) {
            this.createdBy = createdBy;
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

        public SubfolderDto(String name) {
            this.name = name;
        }

        public SubfolderDto(Long id, String name, String localPath, String createdBy) {
            this.id = id;
            this.name = name;
            this.localPath = localPath;
            this.createdBy = createdBy;
        }

        public SubfolderDto() {
        }

        @Override
        public String toString() {
            return "SubfolderDto{" +
                    "id=" + id +
                    ", name='" + name + '\'' +
                    ", localPath='" + localPath + '\'' +
                    ", createdBy='" + createdBy + '\'' +
                    '}';
        }
    }

    public static class DocumentFolderDto {
        private Long id;
        private String fileName;
        private String filePath;
        private String keyword;
        private String description;
        @JsonSerialize(using = BigDecimalCustomDeserializer.class)
        private BigDecimal version;
        private String comment;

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

        @Override
        public String toString() {
            return "DocumentFolderDto{" +
                    "id=" + id +
                    ", fileName='" + fileName + '\'' +
                    ", filePath='" + filePath + '\'' +
                    ", keyword='" + keyword + '\'' +
                    ", description='" + description + '\'' +
                    ", version=" + version +
                    ", comment='" + comment + '\'' +
                    '}';
        }

        public DocumentFolderDto(Long id, String fileName, String filePath, String keyword, String description, BigDecimal version, String comment) {
            this.id = id;
            this.fileName = fileName;
            this.filePath = filePath;
            this.keyword = keyword;
            this.description = description;
            this.version = version;
            this.comment = comment;
        }

        public DocumentFolderDto() {
        }
    }
}
