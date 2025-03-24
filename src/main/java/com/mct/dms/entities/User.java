package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.*;
import com.mct.dms.documentserver.storage.FileStoragePathBuilder;
import com.mct.dms.enumerator.ERole;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.envers.Audited;

import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;

@Entity
@Table(name = "users", schema = "dmsStream")
@Audited(targetAuditMode = NOT_AUDITED)
@JsonInclude(JsonInclude.Include.NON_NULL)
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class  User extends AbstractEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

  //  @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
   // @Size(min = 3, max = 30, message = "Full name  must be between 3 and 30 characters.")
    private String fullName;

    @Column(name = "active")
    private boolean active;

    @Column(unique = true)
   // @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
  //  @Size(min = 3, max = 30, message = "Email  must be between 3 and 30 characters.")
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

   // @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
 //   @Size(min = 8, max = 15, message = "password  must be between 3 and 15 characters.")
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
    private Boolean avatar = false;


}
