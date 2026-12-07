package com.example.Invoicely.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ClientRequestDTO {
    @NotBlank(message = "client name is required")
    private String name;

    @Email(message = "Invalid email")
    private String email;

    private String phoneNumber;

    private String address;

}
