package com.example.Invoicely.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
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

    @DecimalMin(value = "0.0", message = "Tax rate cannot be negative")
    @DecimalMax(value = "100.0", message = "Tax rate cannot be more than 100")
    private BigDecimal taxRate;

    @DecimalMin(value = "0.0", message = "Discount cannot be negative")
    private BigDecimal discount;
    private String notes;

    @NotNull(message = "User is required")
    private Long userId;

    @NotNull(message = "Client is required")
    private Long clientId;

    @Valid
    private List<InvoiceItemRequestDTO> items;
}