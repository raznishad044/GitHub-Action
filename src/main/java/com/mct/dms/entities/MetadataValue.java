package com.mct.dms.entities;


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
    @ManyToOne
    @JoinColumn(name = "label_id")
    private MetadataLabel label;
    @ManyToOne
    @JoinColumn(name = "document_id")
    private DocumentEntity document;

}
