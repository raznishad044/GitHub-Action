package com.mct.dms.dto;

import java.util.List;


public class DocumentEditPermissionDto {

    private List<Long> departmentIds;
    private List<String> departmentRoles;
    private List<Long> notifyUserIds;
    private List<String> notifyUserRoles;

    public List<Long> getDepartmentIds() {
        return departmentIds;
    }

    public void setDepartmentIds(List<Long> departmentIds) {
        this.departmentIds = departmentIds;
    }

    public List<String> getDepartmentRoles() {
        return departmentRoles;
    }

    public void setDepartmentRoles(List<String> departmentRoles) {
        this.departmentRoles = departmentRoles;
    }

    public List<Long> getNotifyUserIds() {
        return notifyUserIds;
    }

    public void setNotifyUserIds(List<Long> notifyUserIds) {
        this.notifyUserIds = notifyUserIds;
    }

    public List<String> getNotifyUserRoles() {
        return notifyUserRoles;
    }

    public void setNotifyUserRoles(List<String> notifyUserRoles) {
        this.notifyUserRoles = notifyUserRoles;
    }

    public DocumentEditPermissionDto(List<Long> departmentIds, List<String> departmentRoles, List<Long> notifyUserIds, List<String> notifyUserRoles) {
        this.departmentIds = departmentIds;
        this.departmentRoles = departmentRoles;
        this.notifyUserIds = notifyUserIds;
        this.notifyUserRoles = notifyUserRoles;
    }

    public DocumentEditPermissionDto() {
    }

    @Override
    public String toString() {
        return "DocumentEditPermissionDto{" +
                "departmentIds=" + departmentIds +
                ", departmentRoles=" + departmentRoles +
                ", notifyUserIds=" + notifyUserIds +
                ", notifyUserRoles=" + notifyUserRoles +
                '}';
    }
}
