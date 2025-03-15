package com.mct.dms.requestDto;

import lombok.*;

public class UnifiedStatusUpdateRequest {

    private Long documentId;
    private Long userId;
    private String status;
    private String statusComments;

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusComments() {
        return statusComments;
    }

    public void setStatusComments(String statusComments) {
        this.statusComments = statusComments;
    }

    public UnifiedStatusUpdateRequest(Long documentId, Long userId, String status, String statusComments) {
        this.documentId = documentId;
        this.userId = userId;
        this.status = status;
        this.statusComments = statusComments;
    }

    public UnifiedStatusUpdateRequest() {
    }

    @Override
    public String toString() {
        return "UnifiedStatusUpdateRequest{" +
                "documentId=" + documentId +
                ", userId=" + userId +
                ", status='" + status + '\'' +
                ", statusComments='" + statusComments + '\'' +
                '}';
    }
}
