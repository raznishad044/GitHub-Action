package com.mct.dms.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class DocumentEditPermissionDto {

    private List<Long> departmentIds;
    private List<String> departmentRoles;
    private List<Long> notifyUserIds;
    private List<String> notifyUserRoles;

}
