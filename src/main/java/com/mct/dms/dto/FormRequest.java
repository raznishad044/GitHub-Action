package com.mct.dms.dto;

import java.util.List;

import com.mct.dms.entities.Field;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter

@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FormRequest {

    private String formName;
    private String title;
    private String heading;
    private List<Field> fields;

}
