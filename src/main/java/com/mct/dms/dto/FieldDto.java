package com.mct.dms.dto;

import java.util.List;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class FieldDto {

    private Long id;
    private String question;
    private String type;
    private List<String> options;

}
