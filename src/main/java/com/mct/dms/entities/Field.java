package com.mct.dms.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "field", schema = "dmsStream")
public class Field {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

  //  @Column(length = 255)
  //  private String subtitle;
    
    // Optional field
  //  @Column(columnDefinition = "TEXT")
  //  private String description; // Optional field
    private String question;  // Name of the field
    private String type;  // Field type (textbox, radio, checkbox)

    // @ManyToOne
    // @JoinColumn(name = "form_id")
    // private Form form;
    @ElementCollection
    private List<String> options = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "section_id")
    private SectionEntity section;

}
