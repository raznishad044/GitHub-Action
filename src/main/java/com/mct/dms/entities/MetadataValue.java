package com.mct.dms.entities;


import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import lombok.extern.java.Log;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class MetadataValue {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String value;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "label_id")
    private MetadataLabel label;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "document_id")
    private DocumentEntity document;

    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "folder_id")
    private Folder folder;
}
