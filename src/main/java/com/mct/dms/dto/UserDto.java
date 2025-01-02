package com.mct.dms.dto;

import lombok.Setter;
import lombok.ToString;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class UserDto {


    private Long id;
    private String fullName; // Assuming you want to expose the full name
    private String email;    // Example, you can add other fields like roles, etc.
    private String department;


}
