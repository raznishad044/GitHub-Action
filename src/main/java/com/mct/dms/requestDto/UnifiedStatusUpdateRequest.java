package com.mct.dms.requestDto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class UnifiedStatusUpdateRequest {

    private Long documentId;
    private Long userId;
    private String status;
    private String statusComments;

}
