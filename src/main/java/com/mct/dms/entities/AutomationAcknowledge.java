package com.mct.dms.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
public class AutomationAcknowledge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "acknowledger_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private User acknowledger;

    @ManyToOne(cascade = CascadeType.REMOVE)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "document_id")
    private DocumentEntity document;

    @Column(name = "acknowledge_status")
    private String acknowledgeStatus; // Status of the acknowledgment (Approved/Rejected)

    @Column(name = "comments")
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
