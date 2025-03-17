package com.mct.dms.responseDto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;


public class DocumentBulkUploadResponse {

    private Long id;
    private String fileName;
    private String filePath;
    private String createdBy;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private Date createdDate;
    @JsonSerialize(using = BigDecimalCustomDeserializer.class)
    private BigDecimal version;
    private String status;
    private String message;

    public DocumentBulkUploadResponse(Long id, String fileName, String success, String s) {
    }

    public DocumentBulkUploadResponse(String originalFilename, boolean b, String invalidFileFormat) {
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "DocumentBulkUploadResponse{" +
                "id=" + id +
                ", fileName='" + fileName + '\'' +
                ", filePath='" + filePath + '\'' +
                ", createdBy='" + createdBy + '\'' +
                ", createdDate=" + createdDate +
                ", version=" + version +
                ", status='" + status + '\'' +
                ", message='" + message + '\'' +
                '}';
    }

    public DocumentBulkUploadResponse(Long id, String fileName, String filePath, String createdBy, Date createdDate, BigDecimal version, String status, String message) {
        this.id = id;
        this.fileName = fileName;
        this.filePath = filePath;
        this.createdBy = createdBy;
        this.createdDate = createdDate;
        this.version = version;
        this.status = status;
        this.message = message;
    }

    public DocumentBulkUploadResponse() {
    }
}
