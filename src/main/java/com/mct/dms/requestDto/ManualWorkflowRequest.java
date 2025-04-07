package com.mct.dms.requestDto;

import java.util.List;

import com.mct.dms.enumerator.WorkflowType;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString

public class ManualWorkflowRequest {

    
    @NotNull(message = "Workflow Type is required")
    private WorkflowType workflowType;
    private String processType;
    private Long initiatorId;
    private Long documentId;
    private List<Long> userIds;
    private String comments;
    private String initiatedBy;

}
