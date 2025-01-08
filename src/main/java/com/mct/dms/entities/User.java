package com.mct.dms.entities;

import java.time.LocalDateTime;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.mct.dms.documentserver.models.AbstractModel;
import com.mct.dms.documentserver.storage.FileStoragePathBuilder;
import com.mct.dms.enumerator.ERole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Entity
@Table(name="users", schema="dmsStream")
public class User extends AbstractModel{


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

     private String fullName;
   // private String displayName;
    //private String organizationName;
    private boolean isActive=false;
    //private String organizationDomain;

    // @Min(value = 1, message = "Organization size must be at least 1")
    // @Max(value = 10000, message = "Organization size cannot exceed 10,000")
   // private int organizationSize;


    @Column(unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    private ERole role;

     // Department Reference for Normal Users
     @ManyToOne(fetch = FetchType.LAZY)
     @JoinColumn(name = "department_id", referencedColumnName = "id", nullable = true)
     @JsonBackReference
     private Department department;

    private String token;
    private String password;


    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime setTokenExpiryDate;
    
    
    private Long otp;

     @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    @JsonManagedReference // Prevent the department from serializing the related PermissionForDocument
    private Set<PermissionForDocument> permissions;

    // @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    // private List<PermissionForDocument> permissions;

    @Transient
    private FileStoragePathBuilder storagePathBuilder;
    private String group;
    private String image;
    private String name;


    public void configure(final long idParam, final String nameParam, final String groupParam) {
        this.id =  idParam;  // the user id
        this.name = nameParam;  // the user name
        this.group = groupParam;  // the group the user belongs to
         this.image = storagePathBuilder.getServerUrl(true) + "/css/img/uid-" + this.id + ".png";
    }
}


