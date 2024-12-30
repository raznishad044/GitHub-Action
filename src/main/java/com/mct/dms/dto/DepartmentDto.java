package com.mct.dms.dto;

import com.mct.dms.entities.Department;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class DepartmentDto {

    private Long id;
   
    private String departmentName;
   
    private Long departmentHead; // Assuming we only need the name of the department head
    //  private List<String> userNames; // Assuming we only want the names of users in the department
 
    private String createdBy;
 
    //  private Set<PermissionForDocument> permissions; // DTO for PermissionForDocument





}
