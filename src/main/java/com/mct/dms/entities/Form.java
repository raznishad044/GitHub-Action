package com.mct.dms.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name = "form", schema = "dmsStream")
public class Form {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //  @Column(unique=true)
    private String formName;

    @OneToMany(mappedBy = "form", cascade = CascadeType.ALL)
    private List<SectionEntity> sections = new ArrayList<>();

    // public void addSection(SectionEntity section) {
    //     sections.add(section);
    //     section.setForm(this); // Ensure the section is linked to this form
    // }

}
