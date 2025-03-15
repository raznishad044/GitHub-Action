package com.mct.dms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;


public class UserAssignAutomationDto {

    private Long id;
    private String workflowName;
    private Long documentId;
    private String initiatedBy;
    private String status;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date timeStamp;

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

    public Date getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(Date timeStamp) {
        this.timeStamp = timeStamp;
    }

    public UserAssignAutomationDto(Long id, String workflowName, Long documentId, String initiatedBy, String status, Date timeStamp) {
        this.id = id;
        this.workflowName = workflowName;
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
                ", documentId=" + documentId +
                ", initiatedBy='" + initiatedBy + '\'' +
                ", status='" + status + '\'' +
                ", timeStamp=" + timeStamp +
                '}';
    }
}


