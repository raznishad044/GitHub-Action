package com.mct.dms.requestDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AutomationHandleUserActionRequest {

    private Long documentId;
    private Long userId;
    private String action;
    private String comment;
}
