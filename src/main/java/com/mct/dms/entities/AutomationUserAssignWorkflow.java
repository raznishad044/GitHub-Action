package com.mct.dms.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Date;

@Entity
//@Table(name = "user_document_assignment")

public class AutomationUserAssignWorkflow {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 100, message = "Workflow name  must be between 3 and 20 characters.")
    private String workflowName;

    @Column(name = "workflow_type")
    private String workflowType;


  //  @Column(name = "document_id")
    private Long documentId; // Change to Long

   // @Column(name = "initiated_by")
    private String initiatedBy;

    @Column(name = "status")
    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 100, message = "status  must be between 3 and 100 characters.")
    private String status;

    private Date requestDate;

    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 100, message = "Comment  must be between 3 and 100 characters.")
    private String comment;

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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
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

    public Date getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(Date requestDate) {
        this.requestDate = requestDate;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public AutomationUserAssignWorkflow() {
    }

    public AutomationUserAssignWorkflow(Long id, User user, String workflowName, String workflowType, Long documentId, String initiatedBy, String status, Date requestDate, String comment) {
        this.id = id;
        this.user = user;
        this.workflowName = workflowName;
        this.workflowType = workflowType;
        this.documentId = documentId;
        this.initiatedBy = initiatedBy;
        this.status = status;
        this.requestDate = requestDate;
        this.comment = comment;
    }

    @Override
    public String toString() {
        return "AutomationUserAssignWorkflow{" +
                "id=" + id +
                ", user=" + user +
                ", workflowName='" + workflowName + '\'' +
                ", workflowType='" + workflowType + '\'' +
                ", documentId=" + documentId +
                ", initiatedBy='" + initiatedBy + '\'' +
                ", status='" + status + '\'' +
                ", requestDate=" + requestDate +
                ", comment='" + comment + '\'' +
                '}';
    }
}
