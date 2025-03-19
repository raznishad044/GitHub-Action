package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.*;
import com.mct.dms.documentserver.storage.FileStoragePathBuilder;
import com.mct.dms.enumerator.ERole;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;

@Entity
@Table(name = "users", schema = "dmsStream")
@Audited(targetAuditMode = NOT_AUDITED)
@JsonInclude(JsonInclude.Include.NON_NULL)

public class  User extends AbstractEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;

    @Column(name = "active")
    private boolean active;

    @Column(unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    private ERole role;

    private String createdBy;

    private String modifiedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", referencedColumnName = "id", nullable = true) // This side owns the relationship
    @JsonBackReference
    private Department department;

    private String token;
    private String password;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime setTokenExpiryDate;

    private Long otp;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    @JsonManagedReference
    private Set<PermissionForDocument> permissions;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private UserProfileEntity profileImage;

    @Transient
    private FileStoragePathBuilder storagePathBuilder;

    @ManyToOne
    @JoinColumn(name = "user_group")
    private Group group;

    private String image;
//    private String name;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private Date createDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private Date modifiedDate;



    private Boolean favorite;
    @OneToOne
    private Permission permissionForEditor;

    @ElementCollection
    @CollectionTable(name = "user_descriptions1")
    private List<String> descriptions;
    private Boolean avatar =false;

//    @Enumerated(EnumType.STRING)
//    @Column(name = "roles", nullable = true)
//    private Roles roles;




    public void configure(final long idParam, final String fullNameParam, final Group groupParam) {
        this.id = idParam;
        this.fullName = fullNameParam;
        this.group = groupParam;
        this.image = storagePathBuilder.getServerUrl(true) + "/css/img/uid-" + this.id + ".png";
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public ERole getRole() {
        return role;
    }

    public void setRole(ERole role) {
        this.role = role;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(String modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDateTime getSetTokenExpiryDate() {
        return setTokenExpiryDate;
    }

    public void setSetTokenExpiryDate(LocalDateTime setTokenExpiryDate) {
        this.setTokenExpiryDate = setTokenExpiryDate;
    }

    public Long getOtp() {
        return otp;
    }

    public void setOtp(Long otp) {
        this.otp = otp;
    }

    public Set<PermissionForDocument> getPermissions() {
        return permissions;
    }

    public void setPermissions(Set<PermissionForDocument> permissions) {
        this.permissions = permissions;
    }

    public UserProfileEntity getProfileImage() {
        return profileImage;
    }

    public void setProfileImage(UserProfileEntity profileImage) {
        this.profileImage = profileImage;
    }

    public FileStoragePathBuilder getStoragePathBuilder() {
        return storagePathBuilder;
    }

    public void setStoragePathBuilder(FileStoragePathBuilder storagePathBuilder) {
        this.storagePathBuilder = storagePathBuilder;
    }

    public Group getGroup() {
        return group;
    }

    public void setGroup(Group group) {
        this.group = group;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public Date getModifiedDate() {
        return modifiedDate;
    }

    public void setModifiedDate(Date modifiedDate) {
        this.modifiedDate = modifiedDate;
    }

    public Boolean getFavorite() {
        return favorite;
    }

    public void setFavorite(Boolean favorite) {
        this.favorite = favorite;
    }

    public Permission getPermissionForEditor() {
        return permissionForEditor;
    }

    public void setPermissionForEditor(Permission permissionForEditor) {
        this.permissionForEditor = permissionForEditor;
    }

    public List<String> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(List<String> descriptions) {
        this.descriptions = descriptions;
    }

    public Boolean getAvatar() {
        return avatar;
    }

    public void setAvatar(Boolean avatar) {
        this.avatar = avatar;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", active=" + active +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", createdBy='" + createdBy + '\'' +
                ", modifiedBy='" + modifiedBy + '\'' +
                ", department=" + department +
                ", token='" + token + '\'' +
                ", password='" + password + '\'' +
                ", setTokenExpiryDate=" + setTokenExpiryDate +
                ", otp=" + otp +
                ", permissions=" + permissions +
                ", profileImage=" + profileImage +
                ", storagePathBuilder=" + storagePathBuilder +
                ", group=" + group +
                ", image='" + image + '\'' +
                ", createDate=" + createDate +
                ", modifiedDate=" + modifiedDate +
                ", favorite=" + favorite +
                ", permissionForEditor=" + permissionForEditor +
                ", descriptions=" + descriptions +
                ", avatar=" + avatar +
                '}';
    }
}
