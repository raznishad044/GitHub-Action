package com.mct.dms.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AutomationBaseWorkflow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ruleName;

    private String createdBy;

    @Column(name = "workflow_type", nullable = false)
    private String workflowType;

    @Column(name = "process_type", nullable = false)
    private String processType;

    @Column(name = "table_name", nullable = false)
    private String tableName;

}
