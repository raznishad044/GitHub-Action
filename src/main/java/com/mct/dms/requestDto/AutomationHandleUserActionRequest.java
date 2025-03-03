package com.mct.dms.requestDto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class AutomationHandleUserActionRequest {

    private Long documentId;
    private Long userId;
    private String action;
    private String comment;
}
