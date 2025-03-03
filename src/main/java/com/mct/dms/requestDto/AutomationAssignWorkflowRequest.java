package com.mct.dms.requestDto;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data

public class AutomationAssignWorkflowRequest {

    private Long documentId;
    private Long workflowTemplateId;
    private Long initiatorUserId;
    private MultipartFile file;
    private Long folderId;

}
