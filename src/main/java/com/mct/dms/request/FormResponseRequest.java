package com.mct.dms.request;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FormResponseRequest {

    private Long userId;
    private Long formId;
    private Map<String, String> responses;

}
