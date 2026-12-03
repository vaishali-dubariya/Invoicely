package com.example.Invoicely.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class InvoiceRequestDTO {
    @NotBlank(message = "Invoice number is required")
    private String invoiceNumber;

    @NotNull(message = "Issue date is required")
    private LocalDate issueDate;

    @NotNull(message = "Due date is required")
    private LocalDate dueDate;

    private BigDecimal taxRate;
    private BigDecimal discount;
    private String notes;

    @NotNull(message = "User is required")
    private Long userId;

    @NotNull(message = "Client is required")
    private Long clientId;

    @Valid
    private List<InvoiceItemRequestDTO> items;
}