package com.example.junie.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeductionRequest {
    private String deductionName;
    private Double percentage;
}
