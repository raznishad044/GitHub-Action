package com.mct.dms.dto;

import java.util.List;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Data
public class PermissionRequestDto {

    private Long documentId;
    private List<Long> departmentIds;
    private List<Long> userIds;
    private List<String> roles;
}
