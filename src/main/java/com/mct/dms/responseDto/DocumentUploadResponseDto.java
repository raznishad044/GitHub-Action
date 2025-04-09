package com.mct.dms.responseDto;

import java.util.List;

public class DocumentUploadResponseDto {

    private List<DocumentBulkUploadResponse> successfullyUploadedDocuments;
    private List<DocumentBulkUploadResponse> duplicateDocuments;

    // Constructors
    public DocumentUploadResponseDto(List<DocumentBulkUploadResponse> successfullyUploadedDocuments, List<DocumentBulkUploadResponse> duplicateDocuments) {
        this.successfullyUploadedDocuments = successfullyUploadedDocuments;
        this.duplicateDocuments = duplicateDocuments;
    }

    // Getters and setters
    public List<DocumentBulkUploadResponse> getSuccessfullyUploadedDocuments() {
        return successfullyUploadedDocuments;
    }

    public void setSuccessfullyUploadedDocuments(List<DocumentBulkUploadResponse> successfullyUploadedDocuments) {
        this.successfullyUploadedDocuments = successfullyUploadedDocuments;
    }

    public List<DocumentBulkUploadResponse> getDuplicateDocuments() {
        return duplicateDocuments;
    }

    public void setDuplicateDocuments(List<DocumentBulkUploadResponse> duplicateDocuments) {
        this.duplicateDocuments = duplicateDocuments;
    }
}
