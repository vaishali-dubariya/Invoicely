package com.example.Invoicely.DTO;

import com.example.Invoicely.enums.Roles;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserRequestDTO {
    @NotBlank(message = "name is required")
    private String name;

    @Email(message = "Invalid email")
    @NotBlank
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    private Roles role;
}
