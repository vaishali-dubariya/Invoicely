package com.example.Invoicely.service;

import com.example.Invoicely.DTO.InvoiceRequestDTO;
import com.example.Invoicely.DTO.InvoiceResponseDTO;

import java.util.List;

public interface InvoiceService {
 InvoiceResponseDTO createInvoice(InvoiceRequestDTO invoiceRequestDTO);
 List<InvoiceResponseDTO> getAllInvoices();
 InvoiceResponseDTO getInvoiceById(Long id);
 List<InvoiceResponseDTO> getInvoicesByUser(Long userId);
 InvoiceResponseDTO updateInvoice(Long id,InvoiceRequestDTO invoiceRequestDTO);
 void deleteInvoice(Long id);
}
