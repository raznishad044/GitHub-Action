package com.mct.dms.entities;

import java.time.LocalDateTime;

import org.hibernate.envers.Audited;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Audited
@Table(name = "baseWorkflow")
public class BaseWorkflow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String initiatedBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime createDate;

    @Column(name = "document_id", nullable = false)
    private Long documentId;

    @Column(name = "initiator_id", nullable = false)
    private Long initiatorId;

    @Column(name = "workflow_type", nullable = false)
    private String workflowType;

    @Column(name = "process_type", nullable = false)
    private String processType;

    @Column(name = "status", nullable = false)
    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 5, max = 20, message = "Status  must be between 3 and 100 characters.")
    private String status;

    @Column(name = "table_name", nullable = false)
    private String tableName;

    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 5, max = 100, message = "Comment  must be between 5 and 100 characters.")
    private String comments;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getInitiatedBy() {
        return initiatedBy;
    }

    public void setInitiatedBy(String initiatedBy) {
        this.initiatedBy = initiatedBy;
    }

    public LocalDateTime getCreateDate() {
        return createDate;
    }

    public void setCreateDate(LocalDateTime createDate) {
        this.createDate = createDate;
    }

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public Long getInitiatorId() {
        return initiatorId;
    }

    public void setInitiatorId(Long initiatorId) {
        this.initiatorId = initiatorId;
    }

    public String getWorkflowType() {
        return workflowType;
    }

    public void setWorkflowType(String workflowType) {
        this.workflowType = workflowType;
    }

    public String getProcessType() {
        return processType;
    }

    public void setProcessType(String processType) {
        this.processType = processType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public BaseWorkflow(Long id, String initiatedBy, LocalDateTime createDate, Long documentId, Long initiatorId, String workflowType, String processType, String status, String tableName, String comments) {
        this.id = id;
        this.initiatedBy = initiatedBy;
        this.createDate = createDate;
        this.documentId = documentId;
        this.initiatorId = initiatorId;
        this.workflowType = workflowType;
        this.processType = processType;
        this.status = status;
        this.tableName = tableName;
        this.comments = comments;
    }

    public BaseWorkflow() {
    }

    @Override
    public String toString() {
        return "BaseWorkflow{" +
                "id=" + id +
                ", initiatedBy='" + initiatedBy + '\'' +
                ", createDate=" + createDate +
                ", documentId=" + documentId +
                ", initiatorId=" + initiatorId +
                ", workflowType='" + workflowType + '\'' +
                ", processType='" + processType + '\'' +
                ", status='" + status + '\'' +
                ", tableName='" + tableName + '\'' +
                ", comments='" + comments + '\'' +
                '}';
    }
}

