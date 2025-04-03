package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "approval")
@Audited
public class Approval {

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "approver_id", nullable = false)
    private User approver; // Approver details

    @ManyToOne(cascade = CascadeType.REMOVE)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "document_id", nullable = false)
    @JsonBackReference
    private DocumentEntity document;

    @Column(name = "approval_status", nullable = false)
    private String approvalStatus; // Approval status (e.g., Approved, Rejected, Pending)

   // @Lob
    private String comments; // Approval comments

    private String statusComments;

    private String approvedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getApprover() {
        return approver;
    }

    public void setApprover(User approver) {
        this.approver = approver;
    }

    public DocumentEntity getDocument() {
        return document;
    }

    public void setDocument(DocumentEntity document) {
        this.document = document;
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

    public String getStatusComments() {
        return statusComments;
    }

    public void setStatusComments(String statusComments) {
        this.statusComments = statusComments;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public Approval(Long id, User approver, DocumentEntity document, String approvalStatus, String comments, String statusComments, String approvedBy) {
        this.id = id;
        this.approver = approver;
        this.document = document;
        this.approvalStatus = approvalStatus;
        this.comments = comments;
        this.statusComments = statusComments;
        this.approvedBy = approvedBy;
    }

    public Approval() {
    }

    @Override
    public String toString() {
        return "Approval{" +
                "id=" + id +
                ", approver=" + approver +
                ", document=" + document +
                ", approvalStatus='" + approvalStatus + '\'' +
                ", comments='" + comments + '\'' +
                ", statusComments='" + statusComments + '\'' +
                ", approvedBy='" + approvedBy + '\'' +
                '}';
    }
}
