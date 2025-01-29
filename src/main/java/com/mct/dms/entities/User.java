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

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name = "users", schema = "dmsStream")
public class User extends AbstractEntity {

    @Column(name = "user_id")
    private Long userId;

    private String fullName;

    @Column(name = "active")
    private boolean active;

    @Column(unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    private ERole role;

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
    @JsonManagedReference
    private Set<PermissionForDocument> permissions;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "permission_id", referencedColumnName = "id")
    private Permission permission;


    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private UserProfileEntity profileImage;

    @ElementCollection
    @CollectionTable(name = "user_favorite_documents", joinColumns = @JoinColumn(name = "user_id"))
    private Set<Long> favoriteDocuments;

    @ElementCollection
    @CollectionTable(name = "user_descriptions", joinColumns = @JoinColumn(name = "user_id"))
    @Column(columnDefinition = "TEXT")
    private List<String> descriptions;

    @Column(name = "can_chat")
    private Boolean canChat = false;

    @Column(name = "can_protect_documents")
    private Boolean canProtectDocuments = false;

    @Transient
    private FileStoragePathBuilder storagePathBuilder;

    @JoinColumn(name = "user_group")
    @ManyToOne
    private Group group;
    private String image;
    private String name;
    private Boolean favorite;
    private Boolean avatar;




    public void configure(final long idParam, final String nameParam, final Group groupParam) {
        this.userId = idParam;
        this.name = nameParam;
        this.group = groupParam;
        this.image = storagePathBuilder.getServerUrl(true) + "/css/img/uid-" + this.userId + ".png";
    }
}