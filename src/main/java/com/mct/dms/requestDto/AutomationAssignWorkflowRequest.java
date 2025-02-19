package com.mct.dms.requestDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class AutomationAssignWorkflowRequest {

    private Long documentId;
    private Long workflowTemplateId;
    private Long initiatorUserId;
    private MultipartFile file;
    private Long folderId;

}
