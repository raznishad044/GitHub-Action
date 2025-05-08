package com.mct.dms.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "form", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"formName", "createdBy"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Form {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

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
    private LocalDateTime createDate;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    @Size(min = 3, max = 15, message = "Signature  must be between 3 and 15 characters.")
    private String signedContent;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String digitalSignature;


    private String submittedBy;


}