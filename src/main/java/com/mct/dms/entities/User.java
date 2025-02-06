package com.mct.dms.entities;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.mct.dms.documentserver.models.AbstractModel;
import com.mct.dms.documentserver.storage.FileStoragePathBuilder;
import com.mct.dms.enumerator.ERole;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.envers.Audited;

import static org.hibernate.envers.RelationTargetAuditMode.NOT_AUDITED;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name = "users", schema = "dmsStream")
@Audited(targetAuditMode = NOT_AUDITED)
public class User extends AbstractEntity {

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
    private String name;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime createDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime modifiedDate;



    private Boolean favorite;
    @OneToOne
    private Permission permissionForEditor;
    // @Column(columnDefinition = "CLOB")
    @ElementCollection
    @CollectionTable(name = "user_descriptions")
    private List<String> descriptions;
    private Boolean avatar;




    public void configure(final long idParam, final String nameParam, final Group groupParam) {
        this.id = idParam;
        this.name = nameParam;
        this.group = groupParam;
        this.image = storagePathBuilder.getServerUrl(true) + "/css/img/uid-" + this.id + ".png";
    }


}
