package com.example.Invoicely.DTO;

import com.example.Invoicely.enums.Status;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class InvoiceStatusRequestDTO {

    @NotNull(message = "Status is required")
    private Status status;
}
