package com.mct.dms.dto;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentUserGetDto {

    private Long id;
    private String email;
    private String fullName;
}
