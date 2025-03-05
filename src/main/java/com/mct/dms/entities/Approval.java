package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "approval")
@Audited
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Approval {

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "approver_id", nullable = false)
    private User approver; // Approver details

    @ManyToOne
    @JoinColumn(name = "document_id", nullable = false)
    @JsonBackReference
    private DocumentEntity document;

    @Column(name = "approval_status", nullable = false)
    private String approvalStatus; // Approval status (e.g., Approved, Rejected, Pending)

   // @Lob
    private String comments; // Approval comments

    private String statusComments;

    private String approvedBy;

}
