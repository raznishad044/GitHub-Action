package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.*;
import com.mct.dms.dto.DepartmentUserGetDto;
import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;

@Entity
@Table(name = "department")
@Audited(targetAuditMode = NOT_AUDITED)
@JsonInclude(JsonInclude.Include.NON_NULL)

@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String departmentName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_head", referencedColumnName = "id", nullable = true)
    @JsonIgnore
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private User departmentHead;

    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY, cascade = CascadeType.ALL) // Corrected
    @JsonManagedReference
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private List<User> users = new ArrayList<>();

    private String createdBy;

    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    @JsonIgnore
    private Set<PermissionForDocument> permissions;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime createDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime modifiedDate;

    private String modifiedBy;

    private String departmentEmail;

    // Custom getter for departmentHead to return UserDto
    @JsonProperty("departmentHead")
    public DepartmentUserGetDto getDepartmentHeadDto() {
        if (departmentHead != null) {
            return new DepartmentUserGetDto(departmentHead.getId(), departmentHead.getEmail(), departmentHead.getFullName());
        }
        return null;
    }

    public String getDepartmentEmail() {
        return departmentEmail;
    }

    public void setDepartmentEmail(String departmentEmail) {
        this.departmentEmail = departmentEmail;
    }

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

    public User getDepartmentHead() {
        return departmentHead;
    }

    public void setDepartmentHead(User departmentHead) {
        this.departmentHead = departmentHead;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Set<PermissionForDocument> getPermissions() {
        return permissions;
    }

    public void setPermissions(Set<PermissionForDocument> permissions) {
        this.permissions = permissions;
    }

    public LocalDateTime getCreateDate() {
        return createDate;
    }

    public void setCreateDate(LocalDateTime createDate) {
        this.createDate = createDate;
    }

    public LocalDateTime getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(LocalDateTime modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public String getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(String modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public Department(Long id, String departmentName, User departmentHead, List<User> users, String createdBy, Set<PermissionForDocument> permissions, LocalDateTime createDate, LocalDateTime modifiedDate, String modifiedBy, String departmentEmail) {
        this.id = id;
        this.departmentName = departmentName;
        this.departmentHead = departmentHead;
        this.users = users;
        this.createdBy = createdBy;
        this.permissions = permissions;
        this.createDate = createDate;
        this.modifiedDate = modifiedDate;
        this.modifiedBy = modifiedBy;
        this.departmentEmail = departmentEmail;
    }

    public Department() {
    }

    @Override
    public String toString() {
        return "Department{" +
                "id=" + id +
                ", departmentName='" + departmentName + '\'' +
                ", departmentHead=" + departmentHead +
                ", users=" + users +
                ", createdBy='" + createdBy + '\'' +
                ", permissions=" + permissions +
                ", createDate=" + createDate +
                ", modifiedDate=" + modifiedDate +
                ", modifiedBy='" + modifiedBy + '\'' +
                ", departmentEmail='" + departmentEmail + '\'' +
                '}';
    }
}