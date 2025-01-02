package com.mct.dms.dto;

import java.util.List;

import com.mct.dms.entities.Department;
import com.mct.dms.entities.User;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class DepartmentDtoList {

    private Long id;
   
    private String departmentName;
   
    private User departmentHead; // Assuming we only need the name of the department head
    //  private List<String> userNames; // Assuming we only want the names of users in the department
 
    private String createdBy;

    // List of users associated with this department
    private List<UserDto> users;



}
