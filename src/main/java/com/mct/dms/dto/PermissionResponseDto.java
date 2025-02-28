package com.mct.dms.dto;

import com.mct.dms.entities.Roles;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PermissionResponseDto {

    private Long id;
    private String documentName;
    private Long userId;
    private String userName;
    private String email;
    private String departmentName;
    private Roles role;
    private Boolean canRead;
    private Boolean canWrite;
    private Boolean canEdit;
    private Boolean canDownload;
    private Boolean canDelete;
}
