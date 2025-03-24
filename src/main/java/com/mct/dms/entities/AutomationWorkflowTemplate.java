package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mct.dms.enumerator.WorkflowProcessType;
import com.mct.dms.enumerator.WorkflowType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Entity
public class AutomationWorkflowTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private WorkflowType workflowType;


    @Enumerated(EnumType.STRING)
    private WorkflowProcessType workflowProcessType;

    @Column(unique = true)
    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 20, message = "Rule name  must be between 5 and 20 characters.")
    private String ruleName;

    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 20, message = "Status  must be between 3 and 20 characters.")
    private String status;


    @ManyToMany
    @JoinTable(
            name = "workflow_template_users",
            joinColumns = @JoinColumn(name = "template_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> users;

    public List<Long> getUserIds() {

        return users.stream().map(User::getId).collect(Collectors.toList());
    }

    private String createdBy;

    private String assignedBy;

    private String lastModifiedby;

    @Column(name = "create_date", nullable = false, updatable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date createDate;

    @Column(name = "modified_date", updatable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date modifiedDate;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(String assignedBy) {
        this.assignedBy = assignedBy;
    }

    public String getLastModifiedby() {
        return lastModifiedby;
    }

    public void setLastModifiedby(String lastModifiedby) {
        this.lastModifiedby = lastModifiedby;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public Date getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Date modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public AutomationWorkflowTemplate(Long id, WorkflowType workflowType, WorkflowProcessType workflowProcessType, String ruleName, String status, List<User> users, String createdBy, String assignedBy, String lastModifiedby, Date createDate, Date modifiedDate) {
        this.id = id;
        this.workflowType = workflowType;
        this.workflowProcessType = workflowProcessType;
        this.ruleName = ruleName;
        this.status = status;
        this.users = users;
        this.createdBy = createdBy;
        this.assignedBy = assignedBy;
        this.lastModifiedby = lastModifiedby;
        this.createDate = createDate;
        this.modifiedDate = modifiedDate;
    }

    public AutomationWorkflowTemplate() {
    }

    @Override
    public String toString() {
        return "AutomationWorkflowTemplate{" +
                "id=" + id +
                ", workflowType=" + workflowType +
                ", workflowProcessType=" + workflowProcessType +
                ", ruleName='" + ruleName + '\'' +
                ", status='" + status + '\'' +
                ", users=" + users +
                ", createdBy='" + createdBy + '\'' +
                ", assignedBy='" + assignedBy + '\'' +
                ", lastModifiedby='" + lastModifiedby + '\'' +
                ", createDate=" + createDate +
                ", modifiedDate=" + modifiedDate +
                '}';
    }
}
