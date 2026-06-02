package com.example.junie.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PayrollRequest {
    private Integer month;
    private Integer year;
    private String institution;
}
