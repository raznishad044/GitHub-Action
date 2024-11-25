package com.mct.dms.entities;

import java.time.LocalDateTime;
import java.util.Set;

import com.mct.dms.enumerator.ERole;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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

public class NormalUsers {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

     @Column(unique = true)
    private String email;

    private String password;
    @Transient
    private String confirmPassword;

    private Boolean isActive;

    @Enumerated(EnumType.STRING)
    @ElementCollection(targetClass = ERole.class)
    private Set<ERole> userRole;

    private String setPasswordToken;

    private LocalDateTime setTokenExpiryDate;

}
