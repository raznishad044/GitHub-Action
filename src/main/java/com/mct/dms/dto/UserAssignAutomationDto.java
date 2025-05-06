package com.mct.dms.dto;

import java.time.LocalDateTime;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;


public class UserAssignAutomationDto {

    private Long id;
    private String workflowName;
    private String workflowType;
    private String workflowProcessType;
    private Long documentId;
    private String initiatedBy;
    private String status;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timeStamp;

    public String getWorkflowType() {
        return workflowType;
    }

    public void setWorkflowType(String workflowType) {
        this.workflowType = workflowType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWorkflowName() {
        return workflowName;
    }

    public void setWorkflowName(String workflowName) {
        this.workflowName = workflowName;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public String getInitiatedBy() {
        return initiatedBy;
    }

    public void setInitiatedBy(String initiatedBy) {
        this.initiatedBy = initiatedBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(LocalDateTime timeStamp) {
        this.timeStamp = timeStamp;
    }

    public UserAssignAutomationDto(Long id, String workflowName, String workflowType, Long documentId, String initiatedBy, String status, LocalDateTime timeStamp) {
        this.id = id;
        this.workflowName = workflowName;
        this.workflowType = workflowType;
        this.documentId = documentId;
        this.initiatedBy = initiatedBy;
        this.status = status;
        this.timeStamp = timeStamp;
    }

    public UserAssignAutomationDto() {
    }

    @Override
    public String toString() {
        return "UserAssignAutomationDto{" +
                "id=" + id +
                ", workflowName='" + workflowName + '\'' +
                ", workflowType='" + workflowType + '\'' +
                ", documentId=" + documentId +
                ", initiatedBy='" + initiatedBy + '\'' +
                ", status='" + status + '\'' +
                ", timeStamp=" + timeStamp +
                '}';
    }
}


