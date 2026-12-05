package com.example.Invoicely.DTO;

import com.example.Invoicely.enums.Roles;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponseDTO {
    private String token;
    private String email;
    private Roles role;
}
