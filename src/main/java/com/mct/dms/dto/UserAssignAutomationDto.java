package com.mct.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class UserAssignAutomationDto {

    private Long id;
    private String workflowName;
    private Long documentId;
    private String documentName;
    private String initiatedBy;
    private String status;

    public UserAssignAutomationDto(Long id, String workflowName, Long documentId, String fileName, String initiatedBy, String status) {
    }
}
