package com.mct.dms.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserAutomationWorkflowResponseDto {

    private String ruleName;
    private String initiatedBy;
    private String documentName;
    private String status;


}
