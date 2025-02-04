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
public class AutomationAcknowledge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "acknowledger_id", nullable = false)
    private User acknowledger;

    @ManyToOne
    @JoinColumn(name = "document_id")
    private DocumentEntity document;

    @Column(name = "acknowledge_status", nullable = false)
    private String acknowledgeStatus; // Status of the acknowledgment (Approved/Rejected)

    @Column(name = "comments")
    private String comments; // Comments provided by the acknowledger

    private String acknowledgedBy;

}
