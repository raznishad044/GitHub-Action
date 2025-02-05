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
public class AutomationApproval {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "document_id")
    private DocumentEntity document;

    @ManyToOne
    @JoinColumn(name = "approver_id", nullable = false)
    private User approver; // Approver details

    @Column(name = "approval_status", nullable = false)
    private String approvalStatus; // Approval status (e.g., Approved, Rejected, Pending)

    // @Lob
    private String comments;

    private String approvedBy;
}
