package com.example.Invoicely.DTO;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InvoiceItemResponseDTO {
    private Long id;

    private String description;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal lineTotal;
}
