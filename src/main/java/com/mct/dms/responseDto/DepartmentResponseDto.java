package com.mct.dms.responseDto;

import lombok.*;


public class DepartmentResponseDto {

    private Long id;
    private String departmentName;
    private String message;
    private String createdBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public DepartmentResponseDto(Long id, String departmentName, String message, String createdBy) {
        this.id = id;
        this.departmentName = departmentName;
        this.message = message;
        this.createdBy = createdBy;
    }

    @Override
    public String toString() {
        return "DepartmentResponseDto{" +
                "id=" + id +
                ", departmentName='" + departmentName + '\'' +
                ", message='" + message + '\'' +
                ", createdBy='" + createdBy + '\'' +
                '}';
    }
}
