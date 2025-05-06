package com.mct.dms.dto;

import java.util.List;


public class PermissionRequestDto {

    private Long documentId;
    private List<Long> departmentIds;
    private List<Long> userIds;
    private List<String> roles;

    public Long getDocumentId() {
        return documentId;
    }

    public void setDocumentId(Long documentId) {
        this.documentId = documentId;
    }

    public List<Long> getDepartmentIds() {
        return departmentIds;
    }

    public void setDepartmentIds(List<Long> departmentIds) {
        this.departmentIds = departmentIds;
    }

    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    public PermissionRequestDto(Long documentId, List<Long> departmentIds, List<Long> userIds, List<String> roles) {
        this.documentId = documentId;
        this.departmentIds = departmentIds;
        this.userIds = userIds;
        this.roles = roles;
    }

    @Override
    public String toString() {
        return "PermissionRequestDto{" +
                "documentId=" + documentId +
                ", departmentIds=" + departmentIds +
                ", userIds=" + userIds +
                ", roles=" + roles +
                '}';
    }

    public PermissionRequestDto() {
    }
}
