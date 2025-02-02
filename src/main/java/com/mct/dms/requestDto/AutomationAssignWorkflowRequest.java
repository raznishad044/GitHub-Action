package com.mct.dms.requestDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class AutomationAssignWorkflowRequest {

    private Long documentId;
    private String ruleName;
    private Long initiatorUserId;

}
