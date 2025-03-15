package com.mct.dms.dto;

import java.util.List;


public class DepartmentDtoList {

    private Long id;

    private String departmentName;

    private Long departmentHeadId;
    private String departmentHeadFullName;
    private String departmentHeadEmail; // Assuming we only need the name of the department head
    //  private List<String> userNames; // Assuming we only want the names of users in the department

    private String createdBy;

    // List of users associated with this department
    private List<UserDto> users;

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

    public Long getDepartmentHeadId() {
        return departmentHeadId;
    }

    public void setDepartmentHeadId(Long departmentHeadId) {
        this.departmentHeadId = departmentHeadId;
    }

    public String getDepartmentHeadFullName() {
        return departmentHeadFullName;
    }

    public void setDepartmentHeadFullName(String departmentHeadFullName) {
        this.departmentHeadFullName = departmentHeadFullName;
    }

    public String getDepartmentHeadEmail() {
        return departmentHeadEmail;
    }

    public void setDepartmentHeadEmail(String departmentHeadEmail) {
        this.departmentHeadEmail = departmentHeadEmail;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public List<UserDto> getUsers() {
        return users;
    }

    public void setUsers(List<UserDto> users) {
        this.users = users;
    }

    public DepartmentDtoList(Long id, String departmentName, Long departmentHeadId, String departmentHeadFullName, String departmentHeadEmail, String createdBy, List<UserDto> users) {
        this.id = id;
        this.departmentName = departmentName;
        this.departmentHeadId = departmentHeadId;
        this.departmentHeadFullName = departmentHeadFullName;
        this.departmentHeadEmail = departmentHeadEmail;
        this.createdBy = createdBy;
        this.users = users;
    }

    public DepartmentDtoList() {
    }

    @Override
    public String toString() {
        return "DepartmentDtoList{" +
                "id=" + id +
                ", departmentName='" + departmentName + '\'' +
                ", departmentHeadId=" + departmentHeadId +
                ", departmentHeadFullName='" + departmentHeadFullName + '\'' +
                ", departmentHeadEmail='" + departmentHeadEmail + '\'' +
                ", createdBy='" + createdBy + '\'' +
                ", users=" + users +
                '}';
    }
}
