package com.example.Invoicely.service;

import com.example.Invoicely.DTO.InvoiceItemRequestDTO;
import com.example.Invoicely.DTO.InvoiceItemResponseDTO;

import java.util.List;

public interface InvoiceItemService {

    InvoiceItemResponseDTO addItem(Long invoiceId, InvoiceItemRequestDTO dto);

    List<InvoiceItemResponseDTO> getItemsByInvoice(Long invoiceId);

    InvoiceItemResponseDTO getItemById(Long id);

    InvoiceItemResponseDTO updateItem(Long id, InvoiceItemRequestDTO dto);

    void deleteItem(Long id);
}