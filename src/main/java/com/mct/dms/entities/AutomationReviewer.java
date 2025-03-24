package com.mct.dms.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
//@Audited
public class AutomationReviewer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "document_id")
    private DocumentEntity document;

    @ManyToOne
    @JoinColumn(name = "reviewer_id")
    private User reviewer; // Reviewer details

    @Column(name = "review_status")
    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 100, message = "status  must be between 3 and 100 characters.")
    private String reviewStatus; // Review status (e.g., Approved, Rejected, Pending)

    @Lob
    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 100, message = "Comment  must be between 3 and 100 characters.")
    @Size(min = 3, max = 100, message = "Comment  must be between 3 and 100 characters.")
    private String comments; // Review comments

    private String reviewedBy;

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public String getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(String reviewStatus) {
        this.reviewStatus = reviewStatus;
    }

    public User getReviewer() {
        return reviewer;
    }

    public void setReviewer(User reviewer) {
        this.reviewer = reviewer;
    }

    public DocumentEntity getDocument() {
        return document;
    }

    public void setDocument(DocumentEntity document) {
        this.document = document;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AutomationReviewer(Long id, DocumentEntity document, User reviewer, String reviewStatus, String comments, String reviewedBy) {
        this.id = id;
        this.document = document;
        this.reviewer = reviewer;
        this.reviewStatus = reviewStatus;
        this.comments = comments;
        this.reviewedBy = reviewedBy;
    }

    public AutomationReviewer() {
    }

    @Override
    public String toString() {
        return "AutomationReviewer{" +
                "id=" + id +
                ", document=" + document +
                ", reviewer=" + reviewer +
                ", reviewStatus='" + reviewStatus + '\'' +
                ", comments='" + comments + '\'' +
                ", reviewedBy='" + reviewedBy + '\'' +
                '}';
    }
}
