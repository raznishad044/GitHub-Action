package com.mct.dms.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
//@Table(name = "user_document_assignment")
@Getter
@Setter
@AllArgsConstructor
public class AutomationUserAssignWorkflow {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private User user;

    private String workflowName;

    @Column(name = "workflow_type")
    private String workflowType;

    @Column
    private String workflowProcessType;

    private Long documentId; // Change to Long

    // @Column(name = "initiated_by")
    private String initiatedBy;

    @Column(name = "status")
    private String status;

    private LocalDateTime requestDate;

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

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDateTime requestDate) {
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

    public AutomationUserAssignWorkflow(Long id, User user, String workflowName, String workflowType, Long documentId, String initiatedBy, String status, LocalDateTime requestDate, String comment) {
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
