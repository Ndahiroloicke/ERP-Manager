package com.example.junie.dto;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String district;
    private String mobile;
    private LocalDate dateOfBirth;
    private String employeeId;
    private String department;
    private String position;
    private Double salary;
    private String status;
    private LocalDate joiningDate;
}
