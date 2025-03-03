package com.mct.dms.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NegativeOrZero;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Data
@Table(name = "table_question")
public class TableQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String questions;

    @ManyToOne
    @JoinColumn(name = "table_entity_id")
    private TableEntity tableEntity;
}
