package com.example.Invoicely.controller;

import com.example.Invoicely.DTO.InvoiceItemRequestDTO;
import com.example.Invoicely.model.InvoiceItem;
import com.example.Invoicely.service.InvoiceItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/invoice-items")
@RequiredArgsConstructor
public class InvoiceItemController {
    private final InvoiceItemService invoiceItemService;

    //Add item to an invoice
    // Add item to an invoice
    @PostMapping("/invoice/{invoiceId}")
    public ResponseEntity<InvoiceItem> addItem(
            @PathVariable Long invoiceId,
           @Valid @RequestBody InvoiceItemRequestDTO dto) {

        return new ResponseEntity<>(
                invoiceItemService.addItem(invoiceId, dto),
                HttpStatus.CREATED
        );
    }

    //Get all items of an invoice
    @GetMapping("/invoice/{invoiceId}")
    public ResponseEntity<List<InvoiceItem>> getItemsByInvoice(
            @PathVariable Long invoiceId){
        return ResponseEntity.ok(invoiceItemService.getItemsByInvoice(invoiceId));
    }
    // Get item by ID
    @GetMapping("/{id}")
    public ResponseEntity<InvoiceItem> getItemById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                invoiceItemService.getItemById(id)
        );
    }

    // Update item
    @PutMapping("/{id}")
    public ResponseEntity<InvoiceItem> updateItem(
            @PathVariable Long id,
           @Valid @RequestBody InvoiceItemRequestDTO dto) {

        return ResponseEntity.ok(
                invoiceItemService.updateItem(id, dto)
        );
    }

    // Delete item
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable Long id) {

        invoiceItemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}

