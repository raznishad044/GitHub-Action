package com.mct.dms.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
//@Table(name = "user_document_assignment")

public class AutomationUserAssignWorkflow {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "workflow_name", nullable = false)
    private String workflowName;

    @Column(name = "document_id", nullable = false)
    private Long documentId; // Change to Long

    @Column(name = "initiated_by", nullable = false)
    private String initiatedBy;

    @Column(name = "status", nullable = false)
    private String status;

    private LocalDateTime  requestDate;
}
