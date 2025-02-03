package com.mct.dms.requestDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UnifiedStatusUpdateRequest {

    private Long documentId;
    private Long userId;
    private String status;
    private String statusComments;

}
