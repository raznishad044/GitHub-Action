package com.mct.dms.responseDto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.mct.dms.custmDeserializer.BigDecimalCustomDeserializer;
import lombok.*;

import java.math.BigDecimal;
import java.util.Date;


public class DocumentBulkUploadResponse {

    private String fileName;
    private boolean status;
    private String message;

    public DocumentBulkUploadResponse(String fileName, boolean status, String message) {
        this.fileName = fileName;
        this.status = status;
        this.message = message;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
