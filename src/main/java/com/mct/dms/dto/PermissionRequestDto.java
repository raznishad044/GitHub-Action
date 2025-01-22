package com.mct.dms.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class PermissionRequestDto {

    private Long documentId;
    private List<Long> departmentIds;
    private List<Long> userIds;
    private List<String> roles;
}
