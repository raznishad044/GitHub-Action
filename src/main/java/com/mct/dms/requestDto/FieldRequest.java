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
public class FieldRequest {

   // private String subtitle; // Optional field
   // private String description; // Optional field
    private String question;
    private String type; // e.g., "textbox", "radio", "checkbox"
    private List<String> options; // Only for "radio" or "checkbox"

}
