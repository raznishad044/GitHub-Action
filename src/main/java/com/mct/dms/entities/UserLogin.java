package com.mct.dms.entities;

import lombok.*;

@Data
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserLogin {

    private String email;
    private String password;
}