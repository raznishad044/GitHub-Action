package com.mct.dms.requestDto;

import java.util.List;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Data
public class FieldRequest {

   // private String subtitle; // Optional field
   // private String description; // Optional field
    private String question;
    private String type; // e.g., "textbox", "radio", "checkbox"
    private List<String> options; // Only for "radio" or "checkbox"

}
