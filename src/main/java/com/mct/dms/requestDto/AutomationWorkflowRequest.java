package com.mct.dms.requestDto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.mct.dms.entities.User;
import com.mct.dms.enumerator.WorkflowProcessType;
import com.mct.dms.enumerator.WorkflowType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AutomationWorkflowRequest {

    @NotNull(message = "Workflow Type is required")
    @Pattern(regexp = "ACKNOWLEDGER|REVIEWER|APPROVAL|ESIGN", message = "Invalid workflow type")
    private WorkflowType workflowType;
   private WorkflowProcessType workflowProcessType;
    private String ruleName;
    private List<Long> userIds;
    private String createdBy;
}
