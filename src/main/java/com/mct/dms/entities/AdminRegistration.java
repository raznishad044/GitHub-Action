package com.mct.dms.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.mct.dms.enumerator.ERole;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Data
@Table(name = "admin")
@JsonInclude(JsonInclude.Include.NON_NULL)

public class AdminRegistration {

    private static final Logger log = LoggerFactory.getLogger(User.class);

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NonNull
    @NotBlank(message = "First and last name cannot be empty")
    // @Size(min = 2, max = 100, message = "full name must be between 2 and 100
    // characters")
    private String fullName;

    @NotBlank(message = "Display name cannot be empty")
    private String displayName;

    @NonNull
    // @Email(message = "Email should be valid")
    @NotBlank(message = "Email cannot be empty")
    @Column(unique = true)
    private String email;

    @NotBlank(message = "Organization name cannot be empty")
    private String organizationName;

    @Column(name = "active")
    private boolean active;

    @NotBlank(message = "Organization domain cannot be empty")
    // @Pattern(regexp = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$",
    // message = "Organization domain should be a valid email format")
    private String organizationDomain;

    @Min(value = 1, message = "Organization size must be at least 1")
    @Max(value = 10000, message = "Organization size cannot exceed 10,000")
    private int organizationSize;

    private String token;

    private String password;
    private String image;

    @Transient
    private String confirmPassword;

    @Enumerated(EnumType.STRING)
    private ERole role;

    @OneToOne
    private Permission permissionForEditor;
    @ManyToOne
    @JoinColumn(name = "user_group")
    private Group group;
    private Boolean favorite;

    private Boolean avatar =false;

    @ElementCollection
    @CollectionTable(
            name = "user_descriptions",
            joinColumns = @JoinColumn(name = "admin_registration_id")
    )
    private List<String> descriptions = new ArrayList<>();
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime tokenExpiryDate; // Token expiry date

    // public <E> User(String email, String password, ArrayList<E> es) {
    // }
    // public User(String email, String displayName, String fullName) {
    // }
    // public User(AdminRole providedRole) {
    // }
}
