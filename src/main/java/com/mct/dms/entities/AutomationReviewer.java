package com.mct.dms.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
//@Audited
public class AutomationReviewer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "document_id")
    private DocumentEntity document;

    @ManyToOne
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer; // Reviewer details

    @Column(name = "review_status", nullable = false)
    private String reviewStatus; // Review status (e.g., Approved, Rejected, Pending)

    @Lob
    private String comments; // Review comments

    private String reviewedBy;


}
