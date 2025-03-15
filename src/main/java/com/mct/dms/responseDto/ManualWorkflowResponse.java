package com.mct.dms.responseDto;

import lombok.*;

public class ManualWorkflowResponse {

    private boolean success;
    private String message;
    private String documentStatus;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDocumentStatus() {
        return documentStatus;
    }

    public void setDocumentStatus(String documentStatus) {
        this.documentStatus = documentStatus;
    }

    public ManualWorkflowResponse(boolean success, String message, String documentStatus) {
        this.success = success;
        this.message = message;
        this.documentStatus = documentStatus;
    }

    public ManualWorkflowResponse() {
    }

    @Override
    public String toString() {
        return "ManualWorkflowResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", documentStatus='" + documentStatus + '\'' +
                '}';
    }
}
