package com.mct.dms.dto;

import com.mct.dms.enumerator.AdminRole;
import com.mct.dms.enumerator.ERole;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Setter
@Getter
@AllArgsConstructor@NoArgsConstructor
public class InviteUserDTO {

    private String name;
    private String email;
    private ERole role;

}
