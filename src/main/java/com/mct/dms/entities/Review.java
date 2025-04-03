package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "review")
@Audited
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer; // Reviewer details

    @ManyToOne(cascade = CascadeType.REMOVE)
    @JoinColumn(name = "document_id", nullable = false)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JsonBackReference
    private DocumentEntity document; // Document being reviewed


    private String reviewStatus; // Review status (e.g., Approved, Rejected, Pending)

    @Lob
    private String comments; // Review comments

    private String statusComments;

    private String reviewedBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getReviewStatus() {
        return reviewStatus;
    }

    public void setReviewStatus(String reviewStatus) {
        this.reviewStatus = reviewStatus;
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

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public Review(Long id, User reviewer, DocumentEntity document, String reviewStatus, String comments, String statusComments, String reviewedBy) {
        this.id = id;
        this.reviewer = reviewer;
        this.document = document;
        this.reviewStatus = reviewStatus;
        this.comments = comments;
        this.statusComments = statusComments;
        this.reviewedBy = reviewedBy;
    }

    public Review() {
    }

    @Override
    public String toString() {
        return "Review{" +
                "id=" + id +
                ", reviewer=" + reviewer +
                ", document=" + document +
                ", reviewStatus='" + reviewStatus + '\'' +
                ", comments='" + comments + '\'' +
                ", statusComments='" + statusComments + '\'' +
                ", reviewedBy='" + reviewedBy + '\'' +
                '}';
    }
}
