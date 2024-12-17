package com.mct.dms.entities;

import java.time.LocalDateTime;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import com.mct.dms.enumerator.ERole;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Table(name="normalUser", schema="dmsdb")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class NormalUsers extends User {

    private static final Logger log = LoggerFactory.getLogger(NormalUsers.class);


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;

    //  @Column(unique = true)
    // private String email;

    private String password;
    @Transient
    private String confirmPassword;

    private Boolean isActive;

    @Enumerated(EnumType.STRING)
    @ElementCollection(targetClass = ERole.class)
    private Set<ERole> userRole;

   // @JsonIgnore
    private String setPasswordToken;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private LocalDateTime setTokenExpiryDate;

  //  @Column(unique=true)

   @ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "department_id", nullable = true)
@JsonBackReference  // Breaks the recursive reference cycle
private Department department;
 


    //  @Enumerated(EnumType.STRING)
    // private AdminRole userRole;



}
