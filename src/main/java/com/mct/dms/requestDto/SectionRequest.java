package com.mct.dms.requestDto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SectionRequest {

    private String title;
    private String heading;
    private String description;
    private List<ImageRequest> images;
    private List<FieldRequest> fields;

   

}
