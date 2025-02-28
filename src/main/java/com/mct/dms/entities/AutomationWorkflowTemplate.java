package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.mct.dms.enumerator.WorkflowProcessType;
import com.mct.dms.enumerator.WorkflowType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AutomationWorkflowTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private WorkflowType workflowType;


    @Enumerated(EnumType.STRING)
    private WorkflowProcessType workflowProcessType;

    private String ruleName;

    private String status;


    @ManyToMany
    @JoinTable(
            name = "workflow_template_users",
            joinColumns = @JoinColumn(name = "template_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> users;

    public List<Long> getUserIds() {

        return users.stream().map(User::getId).collect(Collectors.toList());
    }

    private String createdBy;
    private String assignedBy;

    private String lastModifiedby;

    @Column(name = "create_date", nullable = false, updatable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private Date createDate;

    @Column(name = "modified_date")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private Date modifiedDate;

}
