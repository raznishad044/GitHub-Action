package com.mct.dms.entities;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "manual_workflow_status")
public class ManualWorkflowStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "workflow_type")
    private String workflowType;

    @Column(name = "document_id")
    private Long documentId;

    @Column(name = "document_name")
    private String documentName;

    @Column(name = "initiated_by")
    private String initiatedBy;

    @Column(name = "status")
    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    private String status;

    @Column(name = "created_date", nullable = false)
    private Date createdDate;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWorkflowType() {
        return workflowType;
    }

    public void setWorkflowType(String workflowType) {
        this.workflowType = workflowType;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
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

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public ManualWorkflowStatus(Long id, String workflowType, Long documentId, String documentName, String initiatedBy, String status, Date createdDate) {
        this.id = id;
        this.workflowType = workflowType;
        this.documentId = documentId;
        this.documentName = documentName;
        this.initiatedBy = initiatedBy;
        this.status = status;
        this.createdDate = createdDate;
    }

    public ManualWorkflowStatus() {
    }

    @Override
    public String toString() {
        return "ManualWorkflowStatus{" +
                "id=" + id +
                ", workflowType='" + workflowType + '\'' +
                ", documentId=" + documentId +
                ", documentName='" + documentName + '\'' +
                ", initiatedBy='" + initiatedBy + '\'' +
                ", status='" + status + '\'' +
                ", createdDate=" + createdDate +
                '}';
    }
}
