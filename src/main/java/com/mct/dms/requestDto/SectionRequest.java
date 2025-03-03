package com.mct.dms.requestDto;

import java.util.List;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class SectionRequest {

    private String title;
    private String heading;
    private String description;
    private List<ImageRequest> images;
    private List<FieldRequest> fields;

   

}
