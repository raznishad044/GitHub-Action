package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tableEntity")
public class TableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tableName;
    private String tableTitle;

    @ManyToOne
    @JoinColumn(name = "section_id")
  //  @JsonBackReference
    private SectionEntity sectionEntity;

    @OneToMany(mappedBy = "tableEntity")
 //   @JsonManagedReference
    private List<TableQuestion> tableQuestions;

    private Date createdDate;

}
