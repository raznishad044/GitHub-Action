package com.mct.dms.dto;

import com.mct.dms.entities.User;
public class DepartmentDTO {

    private String department;
    private User departmentHead;

    public DepartmentDTO() {
    }

    public DepartmentDTO(String department, User departmentHead) {
        this.department = department;
        this.departmentHead = departmentHead;
    }

    // Getters and Setters
    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public User getDepartmentHead() {
        return departmentHead;
    }

    public void setDepartmentHead(User departmentHead) {
        this.departmentHead = departmentHead;
    }

    @Override
    public String toString() {
        return "DepartmentDTO{" +
                "department='" + department + '\'' +
                ", departmentHead=" + departmentHead +
                '}';
    }
}
