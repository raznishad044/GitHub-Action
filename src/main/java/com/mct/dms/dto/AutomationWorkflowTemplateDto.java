package com.mct.dms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mct.dms.enumerator.WorkflowProcessType;
import com.mct.dms.enumerator.WorkflowType;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;


public class AutomationWorkflowTemplateDto {

    private long workflowTemplateId;
    private String ruleName;
    private WorkflowProcessType workflowMode;
    private WorkflowType workflowType;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdDate;
    private List<Long> userIds;

    public long getWorkflowTemplateId() {
        return workflowTemplateId;
    }

    public void setWorkflowTemplateId(long workflowTemplateId) {
        this.workflowTemplateId = workflowTemplateId;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public WorkflowProcessType getWorkflowMode() {
        return workflowMode;
    }

    public void setWorkflowMode(WorkflowProcessType workflowMode) {
        this.workflowMode = workflowMode;
    }

    public WorkflowType getWorkflowType() {
        return workflowType;
    }

    public void setWorkflowType(WorkflowType workflowType) {
        this.workflowType = workflowType;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
    }

    public AutomationWorkflowTemplateDto(long workflowTemplateId, String ruleName, WorkflowProcessType workflowMode, WorkflowType workflowType, LocalDateTime createdDate, List<Long> userIds) {
        this.workflowTemplateId = workflowTemplateId;
        this.ruleName = ruleName;
        this.workflowMode = workflowMode;
        this.workflowType = workflowType;
        this.createdDate = createdDate;
        this.userIds = userIds;
    }

    public AutomationWorkflowTemplateDto() {
    }

    @Override
    public String toString() {
        return "AutomationWorkflowTemplateDto{" +
                "workflowTemplateId=" + workflowTemplateId +
                ", ruleName='" + ruleName + '\'' +
                ", workflowMode=" + workflowMode +
                ", workflowType=" + workflowType +
                ", createdDate=" + createdDate +
                ", userIds=" + userIds +
                '}';
    }
}
