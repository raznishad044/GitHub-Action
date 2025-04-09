package com.mct.dms.responseDto;

import java.util.List;

public class DocumentUploadResponseDto {

    private List<String> successfullyUploadedDocuments;
    private List<String> existingDocuments;

    // Constructors
    public DocumentUploadResponseDto(List<String> successfullyUploadedDocuments, List<String> existingDocuments) {
        this.successfullyUploadedDocuments = successfullyUploadedDocuments;
        this.existingDocuments = existingDocuments;
    }

    // Getters and setters
    public List<String> getSuccessfullyUploadedDocuments() {
        return successfullyUploadedDocuments;
    }

    public void setSuccessfullyUploadedDocuments(List<String> successfullyUploadedDocuments) {
        this.successfullyUploadedDocuments = successfullyUploadedDocuments;
    }

    public List<String> getExistingDocuments() {
        return existingDocuments;
    }

    public void setExistingDocuments(List<String> existingDocuments) {
        this.existingDocuments = existingDocuments;
    }
}
