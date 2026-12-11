package com.example.Invoicely.controller;

import com.example.Invoicely.DTO.InvoiceRequestDTO;
import com.example.Invoicely.DTO.InvoiceResponseDTO;
import com.example.Invoicely.DTO.InvoiceStatusRequestDTO;
import com.example.Invoicely.service.InvoiceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import com.example.Invoicely.enums.Status;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

@RestController
@RequestMapping("/api/invoices")
@RequiredArgsConstructor
public class InvoiceController {

    private final InvoiceService invoiceService;

    @PostMapping
    public ResponseEntity<InvoiceResponseDTO> createInvoice(
            @Valid @RequestBody InvoiceRequestDTO dto) {

        InvoiceResponseDTO response = invoiceService.createInvoice(dto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /// Example: /api/invoices?status=PAID&page=0&size=5
    @GetMapping
    public ResponseEntity<Page<InvoiceResponseDTO>> getAllInvoices(
            @RequestParam(required = false) Status status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // avoid errors from bad values
        if (page < 0) page = 0;
        if (size < 1 || size > 100) size = 10;

        // newest invoices first
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        return ResponseEntity.ok(invoiceService.getAllInvoices(status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceResponseDTO> getInvoiceById(@PathVariable Long id){
        return ResponseEntity.ok(invoiceService.getInvoiceById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InvoiceResponseDTO> updateInvoice(
            @PathVariable Long id,
            @Valid @RequestBody InvoiceRequestDTO dto) {

        return ResponseEntity.ok(invoiceService.updateInvoice(id, dto));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<InvoiceResponseDTO> updateStatus(@PathVariable Long id,
                                                           @Valid @RequestBody InvoiceStatusRequestDTO dto){
        return ResponseEntity.ok(invoiceService.updateStatus(id,dto.getStatus()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInvoice(@PathVariable Long id) {
        invoiceService.deleteInvoice(id);
        return ResponseEntity.noContent().build();
    }
}
