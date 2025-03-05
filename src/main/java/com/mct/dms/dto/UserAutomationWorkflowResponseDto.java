package com.mct.dms.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class UserAutomationWorkflowResponseDto {

    private String ruleName;
    private String initiatedBy;
    private String documentName;
    private String status;


}
