package com.mct.dms.responseDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AutomaticUserHandleResponse {

    private boolean success;
    private String message;
    private String documentStatus;


}
