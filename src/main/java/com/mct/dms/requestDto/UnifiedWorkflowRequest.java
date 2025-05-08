package com.mct.dms.requestDto;

import java.util.List;

import com.mct.dms.enumerator.WorkflowType;


import jakarta.validation.constraints.NotNull;
import lombok.Data;


@Data
public class UnifiedWorkflowRequest {

    @NotNull(message = "Workflow Type is required")
    private WorkflowType workflowType;
    private String processType;
    private Long initiatorId;
    private Long documentId;
    private List<Long> userIds;
    private String comments;
    private String initiatedBy;

    public WorkflowType getWorkflowType() {
        return workflowType;
    }

    public void setWorkflowType(WorkflowType workflowType) {
        this.workflowType = workflowType;
    }

    public String getProcessType() {
        return processType;
    }

    public void setProcessType(String processType) {
        this.processType = processType;
    }

    public Long getInitiatorId() {
        return initiatorId;
    }

    public void setInitiatorId(Long initiatorId) {
        this.initiatorId = initiatorId;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getInitiatedBy() {
        return initiatedBy;
    }

    public void setInitiatedBy(String initiatedBy) {
        this.initiatedBy = initiatedBy;
    }

    public UnifiedWorkflowRequest(WorkflowType workflowType, String processType, Long initiatorId, Long documentId, List<Long> userIds, String comments, String initiatedBy) {
        this.workflowType = workflowType;
        this.processType = processType;
        this.initiatorId = initiatorId;
        this.documentId = documentId;
        this.userIds = userIds;
        this.comments = comments;
        this.initiatedBy = initiatedBy;
    }

    public UnifiedWorkflowRequest() {
    }

    @Override
    public String toString() {
        return "UnifiedWorkflowRequest{" +
                "workflowType=" + workflowType +
                ", processType='" + processType + '\'' +
                ", initiatorId=" + initiatorId +
                ", documentId=" + documentId +
                ", userIds=" + userIds +
                ", comments='" + comments + '\'' +
                ", initiatedBy='" + initiatedBy + '\'' +
                '}';
    }
}
