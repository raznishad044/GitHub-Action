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
import lombok.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "acknowledge")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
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
    private String acknowledgeStatus; // Status of the acknowledgment (Approved/Rejected)

    @Column(name = "comments")
    private String comments; // Comments provided by the acknowledger

    private String statusComments;

    private String acknowledgedBy;
}
