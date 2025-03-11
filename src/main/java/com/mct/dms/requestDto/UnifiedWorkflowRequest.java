package com.mct.dms.requestDto;

import com.mct.dms.enumerator.WorkflowType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UnifiedWorkflowRequest {

    @NotNull(message = "Workflow Type is required")
    private WorkflowType workflowType;
    private String processType;
    private Long initiatorId;
    private Long documentId;
    private List<Long> userIds;
    private String comments;
    private String initiatedBy;

}
