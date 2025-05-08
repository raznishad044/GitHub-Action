package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.*;
import com.mct.dms.documentserver.storage.FileStoragePathBuilder;
import com.mct.dms.entities.digitalSignature.KeyPairEntity;
import com.mct.dms.enumerator.ERole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;

@Entity
@Table(name = "users")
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

    private String username;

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
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private Department department;

    private String token;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "password_id", referencedColumnName = "id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private UserPassword password;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime setTokenExpiryDate;

    private Long otp;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    @JsonManagedReference

    private Set<PermissionForDocument> permissions;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private UserProfileEntity profileImage;

    @Transient
    private FileStoragePathBuilder storagePathBuilder;

    @ManyToOne
    @JoinColumn(name = "user_group")
    private Group group;

    private String image;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime createDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime modifiedDate;

    private Boolean favorite;

    @OneToOne
    private Permission permissionForEditor;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_descriptions1")
    private List<String> descriptions;

    private Boolean avatar = false;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "key_pair_id", referencedColumnName = "id")
    private KeyPairEntity keyPair;

    @Column(unique = true, nullable = true)
    private String adUserPrincipalName;


    private boolean passwordRedirect=true;

    @Column(unique = true)
    private String userEmail;

}
