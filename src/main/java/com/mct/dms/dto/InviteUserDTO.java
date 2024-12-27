package com.mct.dms.dto;

import com.mct.dms.enumerator.ERole;

import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class InviteUserDTO {
   
    private Long id;
   
    private String email;

   
    private String fullName;

   
    private ERole role;



    private String departmentName; // Optional

    private boolean isActive;  // Added the isActive field




    public InviteUserDTO(Long id,String email, String fullName, ERole role, String departmentName,boolean isActive) {
       this.id=id;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.departmentName = departmentName;
        this.isActive=isActive;
    }

    

}
