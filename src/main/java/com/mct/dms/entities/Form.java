package com.mct.dms.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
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

    private String description;

    @OneToMany(mappedBy = "form")
    private List<SectionEntity> sections = new ArrayList<>();

    public void setUuid() {
        if (uuid == null) {
            uuid = UUID.randomUUID().toString();
        }
    }

    private String createdBy;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @JsonIgnore
    private Date createDate;
}