package com.mct.dms.requestDto;

import com.mct.dms.enumerator.WorkflowType;
import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UnifiedWorkflowRequest {

    private WorkflowType workflowType;
    private String processType;
    private Long initiatorId;
    private Long documentId;
    private List<Long> userIds;
    private String comments;
    private String initiatedBy;
}
