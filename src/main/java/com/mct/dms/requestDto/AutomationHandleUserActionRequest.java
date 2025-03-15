package com.mct.dms.requestDto;


public class AutomationHandleUserActionRequest {

    private Long documentId;
    private Long userId;
    private String action;
    private String comment;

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

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public AutomationHandleUserActionRequest(Long documentId, Long userId, String action, String comment) {
        this.documentId = documentId;
        this.userId = userId;
        this.action = action;
        this.comment = comment;
    }

    public AutomationHandleUserActionRequest() {
    }

    @Override
    public String toString() {
        return "AutomationHandleUserActionRequest{" +
                "documentId=" + documentId +
                ", userId=" + userId +
                ", action='" + action + '\'' +
                ", comment='" + comment + '\'' +
                '}';
    }
}
