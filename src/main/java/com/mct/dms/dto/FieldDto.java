package com.mct.dms.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FieldDto {

    private Long id;
   // private String subtitle;
  //  private String description;
    private String question;
    private String type;
    private List<String> options;

}
