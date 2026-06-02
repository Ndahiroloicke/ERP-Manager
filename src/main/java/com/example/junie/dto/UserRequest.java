package com.example.junie.dto;

import lombok.*;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {
    private Long employeeId;
    private String password;
    private Set<String> roles;
}
