package com.mct.dms.entities;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Table(name = "section")
public class SectionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String heading;
    private String description;

    @ManyToOne
    @JoinColumn(name = "form_id")  // Foreign key to Form entity
  //  @JsonBackReference
    private Form form;

    @OneToMany( mappedBy = "section")
  //  @JsonManagedReference
    private List<Field> fields;


    @OneToMany(mappedBy = "section")
    private List<Image> images;

    @OneToMany(mappedBy = "sectionEntity")
  //  @JsonManagedReference
    private List<TableEntity> tableEntities;




}
