package com.mct.dms.dto;



public class UserAutomationWorkflowResponseDto {

    private String ruleName;
    private String initiatedBy;
    private String documentName;
    private String status;

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getInitiatedBy() {
        return initiatedBy;
    }

    public void setInitiatedBy(String initiatedBy) {
        this.initiatedBy = initiatedBy;
    }

    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public UserAutomationWorkflowResponseDto(String ruleName, String initiatedBy, String documentName, String status) {
        this.ruleName = ruleName;
        this.initiatedBy = initiatedBy;
        this.documentName = documentName;
        this.status = status;
    }

    public UserAutomationWorkflowResponseDto() {
    }

    @Override
    public String toString() {
        return "UserAutomationWorkflowResponseDto{" +
                "ruleName='" + ruleName + '\'' +
                ", initiatedBy='" + initiatedBy + '\'' +
                ", documentName='" + documentName + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
