package com.mct.dms.dto;

import java.util.List;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Data
public class DocumentEditPermissionDto {

    private List<Long> departmentIds;
    private List<String> departmentRoles;
    private List<Long> notifyUserIds;
    private List<String> notifyUserRoles;

}
