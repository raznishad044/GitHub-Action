package com.mct.dms.dto;

import com.mct.dms.documentserver.models.AbstractModel;
import com.mct.dms.entities.Group;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Data
public class UserDto extends AbstractModel {

    private Long id;
    private String fullName;
    private String email;
    private String department;
    private Group group;

}
