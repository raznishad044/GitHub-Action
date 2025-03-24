package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "acknowledge")
@Audited
@JsonInclude(JsonInclude.Include.NON_NULL)

public class Acknowledge {

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "acknowledger_id", nullable = false)
    private User acknowledger; // User who acknowledged the document (like a reviewer)

    @ManyToOne
    @JoinColumn(name = "document_id", nullable = false)
    @JsonBackReference
    private DocumentEntity document; // The document being acknowledged

    @Column(name = "acknowledge_status", nullable = false)
    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 50, message = "Form name must be between 3 and 50 characters.")
    private String acknowledgeStatus; // Status of the acknowledgment (Approved/Rejected)

    @Column(name = "comments")
    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 100, message = "Form name must be between 3 and 50 characters.")
    private String comments; // Comments provided by the acknowledger

    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 100, message = "Form name must be between 3 and 50 characters.")
    private String statusComments;

    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    private String acknowledgedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getAcknowledger() {
        return acknowledger;
    }

    public void setAcknowledger(User acknowledger) {
        this.acknowledger = acknowledger;
    }

    public DocumentEntity getDocument() {
        return document;
    }

    public void setDocument(DocumentEntity document) {
        this.document = document;
    }

    public String getAcknowledgeStatus() {
        return acknowledgeStatus;
    }

    public void setAcknowledgeStatus(String acknowledgeStatus) {
        this.acknowledgeStatus = acknowledgeStatus;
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

    public String getAcknowledgedBy() {
        return acknowledgedBy;
    }

    public void setAcknowledgedBy(String acknowledgedBy) {
        this.acknowledgedBy = acknowledgedBy;
    }

    public Acknowledge(Long id, User acknowledger, DocumentEntity document, String acknowledgeStatus, String comments, String statusComments, String acknowledgedBy) {
        this.id = id;
        this.acknowledger = acknowledger;
        this.document = document;
        this.acknowledgeStatus = acknowledgeStatus;
        this.comments = comments;
        this.statusComments = statusComments;
        this.acknowledgedBy = acknowledgedBy;
    }

    public Acknowledge() {
    }

    @Override
    public String toString() {
        return "Acknowledge{" +
                "id=" + id +
                ", acknowledger=" + acknowledger +
                ", document=" + document +
                ", acknowledgeStatus='" + acknowledgeStatus + '\'' +
                ", comments='" + comments + '\'' +
                ", statusComments='" + statusComments + '\'' +
                ", acknowledgedBy='" + acknowledgedBy + '\'' +
                '}';
    }
}
