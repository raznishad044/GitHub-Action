package com.mct.dms.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Data
public class ResetPasswordRequestDto {

    private String email;
    private String otp;
    private String newPassword;

}
