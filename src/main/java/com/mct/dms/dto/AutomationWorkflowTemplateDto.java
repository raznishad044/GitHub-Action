package com.mct.dms.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mct.dms.enumerator.WorkflowProcessType;
import com.mct.dms.enumerator.WorkflowType;
import lombok.*;

import java.util.Date;
import java.util.List;

@Getter
@Data
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AutomationWorkflowTemplateDto {

    private long workflowTemplateId;
    private String ruleName;
    private WorkflowProcessType workflowMode;
    private WorkflowType workflowType;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private Date createdDate;
    private List<Long> userIds;
}
