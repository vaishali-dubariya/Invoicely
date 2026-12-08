package com.example.Invoicely.service;

import com.example.Invoicely.DTO.InvoiceRequestDTO;
import com.example.Invoicely.DTO.InvoiceResponseDTO;
import com.example.Invoicely.enums.Status;

import java.util.List;

public interface InvoiceService {
 InvoiceResponseDTO createInvoice(InvoiceRequestDTO invoiceRequestDTO);
 List<InvoiceResponseDTO> getAllInvoices();
 InvoiceResponseDTO getInvoiceById(Long id);
 InvoiceResponseDTO updateInvoice(Long id,InvoiceRequestDTO invoiceRequestDTO);
 void deleteInvoice(Long id);
 InvoiceResponseDTO updateStatus(Long id, Status newStatus);
}
