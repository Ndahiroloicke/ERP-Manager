package com.example.junie.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "deductions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Deduction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String deductionName;

    @Column(nullable = false)
    private Double percentage;
}
