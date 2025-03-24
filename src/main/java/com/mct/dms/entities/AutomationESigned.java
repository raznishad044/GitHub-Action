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
    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    private String esigned_status; // Review status (e.g., Approved, Rejected, Pending)

    @Lob
    @Pattern(regexp = "^[A-Za-z1-9.,@]+$", message = "Invalid input! Only A-Z, a-z, 1-9, ., ,, and @ are allowed.")
    @Size(min = 3, max = 100, message = "Comment  must be between 3 and 100 characters.")
    private String comments; // Review comments

}
