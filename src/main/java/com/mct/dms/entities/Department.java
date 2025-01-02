package com.mct.dms.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Table(name="department",schema = "db")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Department {

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String departmentName;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_head", referencedColumnName = "id", nullable = true) 
    private User departmentHead;


    @OneToMany(mappedBy = "department", fetch = FetchType.EAGER,cascade = CascadeType.ALL)  // Marks this side as the forward reference
    private List<User> users = new ArrayList<>();

    private String createdBy;


    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    @JsonManagedReference // Prevent the department from serializing the related PermissionForDocument
    private Set<PermissionForDocument> permissions;

}