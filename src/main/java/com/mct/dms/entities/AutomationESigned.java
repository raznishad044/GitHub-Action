package com.mct.dms.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AutomationESigned {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "esigner_id", nullable = false)
    private User esigner;

    @Column(name = "esigned_status", nullable = false)
    private String esigned_status; // Review status (e.g., Approved, Rejected, Pending)

    @Lob
    private String comments; // Review comments

}
