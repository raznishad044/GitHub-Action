package com.mct.dms.responseDto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class AutomaticUserHandleResponse {

    private boolean success;
    private String message;
    private String documentStatus;


}
