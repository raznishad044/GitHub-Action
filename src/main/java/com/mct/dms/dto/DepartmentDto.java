package com.mct.dms.dto;

public class DepartmentDto {

    private Long id;
   
    private String departmentName;
   
    private Long departmentHead; // Assuming we only need the name of the department head
    //  private List<String> userNames; // Assuming we only want the names of users in the department
 
    private String createdBy;
 
    //  private Set<PermissionForDocument> permissions; // DTO for PermissionForDocument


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

    public Long getDepartmentHead() {
        return departmentHead;
    }

    public void setDepartmentHead(Long departmentHead) {
        this.departmentHead = departmentHead;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public DepartmentDto(Long id, String departmentName, Long departmentHead, String createdBy) {
        this.id = id;
        this.departmentName = departmentName;
        this.departmentHead = departmentHead;
        this.createdBy = createdBy;
    }

    public DepartmentDto() {
    }

    @Override
    public String toString() {
        return "DepartmentDto{" +
                "id=" + id +
                ", departmentName='" + departmentName + '\'' +
                ", departmentHead=" + departmentHead +
                ", createdBy='" + createdBy + '\'' +
                '}';
    }
}
