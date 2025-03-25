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
public class AutomationAcknowledge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "acknowledger_id")
    private User acknowledger;

    @ManyToOne
    @JoinColumn(name = "document_id")
    private DocumentEntity document;

    @Column(name = "acknowledge_status")
       @Size(min = 3, max = 100, message = "status  must be between 3 and 100 characters.")
    private String acknowledgeStatus; // Status of the acknowledgment (Approved/Rejected)

    @Column(name = "comments")
    @Size(min = 3, max = 100, message = "Comment  must be between 3 and 100 characters.")
    private String comments; // Comments provided by the acknowledger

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

    public String getAcknowledgedBy() {
        return acknowledgedBy;
    }

    public void setAcknowledgedBy(String acknowledgedBy) {
        this.acknowledgedBy = acknowledgedBy;
    }

    public AutomationAcknowledge(Long id, User acknowledger, DocumentEntity document, String acknowledgeStatus, String comments, String acknowledgedBy) {
        this.id = id;
        this.acknowledger = acknowledger;
        this.document = document;
        this.acknowledgeStatus = acknowledgeStatus;
        this.comments = comments;
        this.acknowledgedBy = acknowledgedBy;
    }

    public AutomationAcknowledge() {
    }

    @Override
    public String toString() {
        return "AutomationAcknowledge{" +
                "id=" + id +
                ", acknowledger=" + acknowledger +
                ", document=" + document +
                ", acknowledgeStatus='" + acknowledgeStatus + '\'' +
                ", comments='" + comments + '\'' +
                ", acknowledgedBy='" + acknowledgedBy + '\'' +
                '}';
    }
}
