package com.mct.dms.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Data
@Table(name = "form")
public class Form {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //  @Column(unique=true)
    private String formName;

    @Column(unique = true)
    private String uuid;

    @Column(unique = true)
    private String formLink;

    @OneToMany(mappedBy = "form")
    private List<SectionEntity> sections = new ArrayList<>();

//    @PrePersist
//    public void generateId() {
//        if (id == null) {
//            id = UUID.randomUUID().toString();
//        }
//    }

    public void setUuid() {
        if (uuid == null) {
            uuid = UUID.randomUUID().toString();
        }

    }
}