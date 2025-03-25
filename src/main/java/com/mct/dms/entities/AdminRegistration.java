package com.mct.dms.entities;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.mct.dms.enumerator.ERole;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.NonNull;


@Entity
@Table(name = "admin")
@JsonInclude(JsonInclude.Include.NON_NULL)

public class AdminRegistration  extends AbstractEntity{

    private static final Logger log = LoggerFactory.getLogger(User.class);

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;


    @NotBlank(message = "First and last name cannot be empty")
    @Size(min = 3, max = 50, message = "Full name must be between 3 and 50 characters.")
    private String fullName;

    @NotBlank(message = "Display name cannot be empty")
    @Size(min = 3, max = 50, message = "Display name must be between 3 and 50 characters.")
    private String displayName;

    @NonNull
    // @Email(message = "Email should be valid")
    @NotBlank(message = "Email cannot be empty")
    @Column(unique = true)
    @Size(min = 3, max = 50, message = "Email must be between 3 and 50 characters.")
    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    private String email;

    @NotBlank(message = "Organization name cannot be empty")
    @Size(min = 3, max = 50, message = "Oraganization  name must be between 3 and 50 characters.")
    private String organizationName;

    @Column(name = "active")
    private boolean active;

    @NotBlank(message = "Organization domain cannot be empty")
    @Size(min = 3, max = 50, message = "Organization domain must be between 3 and 50 characters.")
    private String organizationDomain;

    @Min(value = 1, message = "Organization size must be at least 1")
    @Max(value = 10000, message = "Organization size cannot exceed 10,000")
    private int organizationSize;

    private String token;


    @Size(min = 8, max = 20, message = "Password  must be between 3 and 20 characters.")
    private String password;

    private String image;

    @Transient
    @Size(min = 8, max = 20, message = "Password  must be between 3 and 20 characters.")
    private String confirmPassword;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)  
    private ERole role;

    @OneToOne
    private Permission permissionForEditor;
    @ManyToOne
    @JoinColumn(name = "user_group")
    private Group group;
    private Boolean favorite;

    private Boolean avatar =false;

    @ElementCollection
    @CollectionTable(name = "user_descriptions")
    private List<String> descriptions;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime tokenExpiryDate; // Token expiry date

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public @NonNull String getFullName() {
        return fullName;
    }

    public void setFullName(@NonNull String fullName) {
        this.fullName = fullName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public @NonNull String getEmail() {
        return email;
    }

    public void setEmail(@NonNull String email) {
        this.email = email;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getOrganizationDomain() {
        return organizationDomain;
    }

    public void setOrganizationDomain(String organizationDomain) {
        this.organizationDomain = organizationDomain;
    }

    public int getOrganizationSize() {
        return organizationSize;
    }

    public void setOrganizationSize(int organizationSize) {
        this.organizationSize = organizationSize;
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

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public ERole getRole() {
        return role;
    }

    public void setRole(ERole role) {
        this.role = role;
    }

    public Permission getPermissionForEditor() {
        return permissionForEditor;
    }

    public void setPermissionForEditor(Permission permissionForEditor) {
        this.permissionForEditor = permissionForEditor;
    }

    public Group getGroup() {
        return group;
    }

    public void setGroup(Group group) {
        this.group = group;
    }

    public Boolean getFavorite() {
        return favorite;
    }

    public void setFavorite(Boolean favorite) {
        this.favorite = favorite;
    }

    public Boolean getAvatar() {
        return avatar;
    }

    public void setAvatar(Boolean avatar) {
        this.avatar = avatar;
    }

    public List<String> getDescriptions() {
        return descriptions;
    }

    public void setDescriptions(List<String> descriptions) {
        this.descriptions = descriptions;
    }

    public LocalDateTime getTokenExpiryDate() {
        return tokenExpiryDate;
    }

    public void setTokenExpiryDate(LocalDateTime tokenExpiryDate) {
        this.tokenExpiryDate = tokenExpiryDate;
    }

    @Override
    public String toString() {
        return "AdminRegistration{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", displayName='" + displayName + '\'' +
                ", email='" + email + '\'' +
                ", organizationName='" + organizationName + '\'' +
                ", active=" + active +
                ", organizationDomain='" + organizationDomain + '\'' +
                ", organizationSize=" + organizationSize +
                ", token='" + token + '\'' +
                ", password='" + password + '\'' +
                ", image='" + image + '\'' +
                ", confirmPassword='" + confirmPassword + '\'' +
                ", role=" + role +
                ", permissionForEditor=" + permissionForEditor +
                ", group=" + group +
                ", favorite=" + favorite +
                ", avatar=" + avatar +
                ", descriptions=" + descriptions +
                ", tokenExpiryDate=" + tokenExpiryDate +
                '}';
    }
}
