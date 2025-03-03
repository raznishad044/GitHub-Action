package com.mct.dms.responseDto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DepartmentResponseDto {

    private Long id;
    private String departmentName;
    private String message;
    private String createdBy;
}
