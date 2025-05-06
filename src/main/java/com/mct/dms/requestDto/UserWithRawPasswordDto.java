package com.mct.dms.requestDto;

import com.mct.dms.entities.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserWithRawPasswordDto {

    private User user;
    private String rawPassword;
}
