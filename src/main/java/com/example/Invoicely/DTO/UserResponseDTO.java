package com.example.Invoicely.DTO;

import com.example.Invoicely.enums.Roles;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserResponseDTO {

    private Long id;

    private String name;

    private String email;

    private Roles role;

    private LocalDateTime createdAt;
}
