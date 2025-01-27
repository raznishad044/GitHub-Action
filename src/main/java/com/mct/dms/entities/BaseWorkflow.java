package com.mct.dms.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
@Entity
@Getter
@Setter
@Table(name = "baseWorkflow", schema = "dmsStream")
public class BaseWorkflow {

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "document_id", nullable = false)
    private Long documentId;

    @Column(name = "initiator_id", nullable = false)
    private Long initiatorId;

    @Column(name = "workflow_type", nullable = false)
    private String workflowType;

    @Column(name = "process_type", nullable = false)
    private String processType;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "table_name", nullable = false)
    private String tableName;

    private String comments;

}
