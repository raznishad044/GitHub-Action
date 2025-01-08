package com.mct.dms.entities;

import java.util.List;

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
@Table(name="field", schema="dmsStream")
public class Field {

     @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;  // Name of the field
    private String type;  // Field type (textbox, radio, checkbox)

    @ManyToOne
    @JoinColumn(name = "form_id")
    private Form form;

    @ElementCollection
    private List<String> options;  // Options for radio or checkbox fields (can be null for textbox)


}
