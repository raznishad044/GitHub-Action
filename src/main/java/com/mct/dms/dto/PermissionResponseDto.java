package com.mct.dms.dto;

import com.mct.dms.enumerator.Roles;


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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDocumentName() {
        return documentName;
    }

    public void setDocumentName(String documentName) {
        this.documentName = documentName;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public Roles getRole() {
        return role;
    }

    public void setRole(Roles role) {
        this.role = role;
    }

    public Boolean getCanRead() {
        return canRead;
    }

    public void setCanRead(Boolean canRead) {
        this.canRead = canRead;
    }

    public Boolean getCanWrite() {
        return canWrite;
    }

    public void setCanWrite(Boolean canWrite) {
        this.canWrite = canWrite;
    }

    public Boolean getCanEdit() {
        return canEdit;
    }

    public void setCanEdit(Boolean canEdit) {
        this.canEdit = canEdit;
    }

    public Boolean getCanDownload() {
        return canDownload;
    }

    public void setCanDownload(Boolean canDownload) {
        this.canDownload = canDownload;
    }

    public Boolean getCanDelete() {
        return canDelete;
    }

    public void setCanDelete(Boolean canDelete) {
        this.canDelete = canDelete;
    }

    @Override
    public String toString() {
        return "PermissionResponseDto{" +
                "id=" + id +
                ", documentName='" + documentName + '\'' +
                ", userId=" + userId +
                ", userName='" + userName + '\'' +
                ", email='" + email + '\'' +
                ", departmentName='" + departmentName + '\'' +
                ", role=" + role +
                ", canRead=" + canRead +
                ", canWrite=" + canWrite +
                ", canEdit=" + canEdit +
                ", canDownload=" + canDownload +
                ", canDelete=" + canDelete +
                '}';
    }

    public PermissionResponseDto(Long id, String documentName, Long userId, String userName, String email, String departmentName, Roles role, Boolean canRead, Boolean canWrite, Boolean canEdit, Boolean canDownload, Boolean canDelete) {
        this.id = id;
        this.documentName = documentName;
        this.userId = userId;
        this.userName = userName;
        this.email = email;
        this.departmentName = departmentName;
        this.role = role;
        this.canRead = canRead;
        this.canWrite = canWrite;
        this.canEdit = canEdit;
        this.canDownload = canDownload;
        this.canDelete = canDelete;
    }

    public PermissionResponseDto() {
    }
}
