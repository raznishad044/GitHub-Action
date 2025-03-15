package com.mct.dms.responseDto;

import lombok.*;

public class AutomaticUserHandleResponse {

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

    public AutomaticUserHandleResponse(boolean success, String message, String documentStatus) {
        this.success = success;
        this.message = message;
        this.documentStatus = documentStatus;
    }

    public AutomaticUserHandleResponse() {
    }

    @Override
    public String toString() {
        return "AutomaticUserHandleResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", documentStatus='" + documentStatus + '\'' +
                '}';
    }
}
