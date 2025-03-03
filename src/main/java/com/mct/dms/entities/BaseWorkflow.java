package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Audited
@Data
@Table(name = "baseWorkflow")
public class BaseWorkflow {

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

     private String initiatedBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime createDate;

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
