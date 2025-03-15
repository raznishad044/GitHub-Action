package com.mct.dms.responseDto;

import lombok.*;

public class AutomationWorkflowResponse {

    private String message;
    private String documentStatus;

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

    public AutomationWorkflowResponse(String message, String documentStatus) {
        this.message = message;
        this.documentStatus = documentStatus;
    }

    public AutomationWorkflowResponse() {
    }

    @Override
    public String toString() {
        return "AutomationWorkflowResponse{" +
                "message='" + message + '\'' +
                ", documentStatus='" + documentStatus + '\'' +
                '}';
    }
}
