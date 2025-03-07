package com.mct.dms.entities.digitalSignature;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
public class KeyPairEntity {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String privateKey;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String publicKey;



}