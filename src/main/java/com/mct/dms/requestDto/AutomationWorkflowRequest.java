package com.mct.dms.requestDto;

import java.util.List;

import com.mct.dms.enumerator.WorkflowProcessType;
import com.mct.dms.enumerator.WorkflowType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class AutomationWorkflowRequest {

    @NotNull(message = "Workflow Type is required")
    @Pattern(regexp = "ACKNOWLEDGER|REVIEWER|APPROVAL|ESIGN", message = "Invalid workflow type")
    private WorkflowType workflowType;
   private WorkflowProcessType workflowProcessType;
    private String ruleName;
    private List<Long> userIds;
    private String createdBy;

    public WorkflowType getWorkflowType() {
        return workflowType;
    }

    public void setWorkflowType(WorkflowType workflowType) {
        this.workflowType = workflowType;
    }

    public WorkflowProcessType getWorkflowProcessType() {
        return workflowProcessType;
    }

    public void setWorkflowProcessType(WorkflowProcessType workflowProcessType) {
        this.workflowProcessType = workflowProcessType;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public AutomationWorkflowRequest(WorkflowType workflowType, WorkflowProcessType workflowProcessType, String ruleName, List<Long> userIds, String createdBy) {
        this.workflowType = workflowType;
        this.workflowProcessType = workflowProcessType;
        this.ruleName = ruleName;
        this.userIds = userIds;
        this.createdBy = createdBy;
    }

    public AutomationWorkflowRequest() {
    }

    @Override
    public String toString() {
        return "AutomationWorkflowRequest{" +
                "workflowType=" + workflowType +
                ", workflowProcessType=" + workflowProcessType +
                ", ruleName='" + ruleName + '\'' +
                ", userIds=" + userIds +
                ", createdBy='" + createdBy + '\'' +
                '}';
    }
}
