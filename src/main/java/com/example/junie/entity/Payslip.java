package com.example.junie.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "payslips", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"employee_id", "month", "year"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payslip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(nullable = false)
    private Double baseSalary;

    @Column(nullable = false)
    private Double houseAmount;

    @Column(nullable = false)
    private Double transportAmount;

    @Column(nullable = false)
    private Double grossSalary;

    @Column(nullable = false)
    private Double taxAmount;

    @Column(nullable = false)
    private Double pensionAmount;

    @Column(nullable = false)
    private Double medicalInsuranceAmount;

    @Column(nullable = false)
    private Double othersAmount;

    @Column(nullable = false)
    private Double netSalary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PayslipStatus status;

    @Column(nullable = false)
    private Integer month;

    @Column(name = "year", nullable = false)
    private Integer year;

    private String institution;

    public enum PayslipStatus {
        PENDING, PAID
    }
}
