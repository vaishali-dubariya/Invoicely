package com.example.Invoicely.DTO;

import com.example.Invoicely.enums.Status;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
@Data
public class InvoiceResponseDTO {
    private Long id;
    private String invoiceNumber;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private Status status;
    private BigDecimal taxRate;
    private BigDecimal discount;
    private BigDecimal subtotal;
    private BigDecimal totalAmount;
    private String notes;
    private UserResponseDTO user;
    private ClientResponseDTO client;
    private List<InvoiceItemResponseDTO> items;
}
