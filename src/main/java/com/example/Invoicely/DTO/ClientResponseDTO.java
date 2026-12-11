package com.example.Invoicely.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ClientResponseDTO {
    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String address;
    private LocalDateTime createdAt;
    private UserResponseDTO user;
}
