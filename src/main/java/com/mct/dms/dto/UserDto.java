package com.mct.dms.dto;

import com.mct.dms.documentserver.models.AbstractModel;
import com.mct.dms.entities.Group;


public class UserDto extends AbstractModel {

    private Long id;
    private String fullName;
    private String email;
    private String department;
    private Group group;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Group getGroup() {
        return group;
    }

    public void setGroup(Group group) {
        this.group = group;
    }

    public UserDto(Long id, String fullName, String email, String department, Group group) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.department = department;
        this.group = group;
    }

    public UserDto() {
    }

    @Override
    public String toString() {
        return "UserDto{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", department='" + department + '\'' +
                ", group=" + group +
                '}';
    }
}
