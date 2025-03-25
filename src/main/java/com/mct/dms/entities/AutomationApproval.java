package com.mct.dms.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
public class AutomationApproval {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "document_id")
    private DocumentEntity document;

    @ManyToOne
    @JoinColumn(name = "approver_id")
    private User approver; // Approver details

    @Column(name = "approval_status")
    private String approvalStatus; // Approval status (e.g., Approved, Rejected, Pending)

    @Size(min = 3, max = 100, message = "Comment  must be between 3 and 100 characters.")
    private String comments;

    private String approvedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public DocumentEntity getDocument() {
        return document;
    }

    public void setDocument(DocumentEntity document) {
        this.document = document;
    }

    public User getApprover() {
        return approver;
    }

    public void setApprover(User approver) {
        this.approver = approver;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public AutomationApproval(Long id, DocumentEntity document, User approver, String approvalStatus, String comments, String approvedBy) {
        this.id = id;
        this.document = document;
        this.approver = approver;
        this.approvalStatus = approvalStatus;
        this.comments = comments;
        this.approvedBy = approvedBy;
    }

    public AutomationApproval() {
    }

    @Override
    public String toString() {
        return "AutomationApproval{" +
                "id=" + id +
                ", document=" + document +
                ", approver=" + approver +
                ", approvalStatus='" + approvalStatus + '\'' +
                ", comments='" + comments + '\'' +
                ", approvedBy='" + approvedBy + '\'' +
                '}';
    }
}
