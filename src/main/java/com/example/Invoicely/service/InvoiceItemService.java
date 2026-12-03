package com.example.Invoicely.service;

import com.example.Invoicely.DTO.InvoiceItemRequestDTO;
import com.example.Invoicely.model.InvoiceItem;

import java.util.List;

public interface InvoiceItemService {

    InvoiceItem addItem(Long invoiceId, InvoiceItemRequestDTO dto);

    List<InvoiceItem> getItemsByInvoice(Long invoiceId);

    InvoiceItem getItemById(Long id);

    InvoiceItem updateItem(Long id, InvoiceItemRequestDTO dto);

    void deleteItem(Long id);
}