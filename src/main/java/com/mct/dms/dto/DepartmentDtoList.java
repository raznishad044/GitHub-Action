package com.mct.dms.dto;

import java.util.List;

import com.mct.dms.entities.Department;
import com.mct.dms.entities.User;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Data
public class DepartmentDtoList {

    private Long id;

    private String departmentName;

    private Long departmentHeadId;
    private String departmentHeadFullName;
    private String departmentHeadEmail; // Assuming we only need the name of the department head
    //  private List<String> userNames; // Assuming we only want the names of users in the department

    private String createdBy;

    // List of users associated with this department
    private List<UserDto> users;



}
