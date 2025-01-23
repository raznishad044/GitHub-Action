package com.mct.dms.entities;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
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
import lombok.ToString;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Table(name = "section", schema = "dmsStream")
public class SectionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String heading;
    private String description;

    @ManyToOne
    @JoinColumn(name = "form_id")  // Foreign key to Form entity
    private Form form;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "section")
    private List<Field> fields;

    // public void addField(Field field) {
    //     fields.add(field);
    //     field.setSection(this); // Ensure the field is linked to this section
    // }

}
