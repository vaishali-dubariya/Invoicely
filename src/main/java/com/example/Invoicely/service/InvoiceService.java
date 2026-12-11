package com.example.Invoicely.service;

import com.example.Invoicely.DTO.InvoiceRequestDTO;
import com.example.Invoicely.DTO.InvoiceResponseDTO;
import com.example.Invoicely.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InvoiceService {
 InvoiceResponseDTO createInvoice(InvoiceRequestDTO invoiceRequestDTO);
 Page<InvoiceResponseDTO> getAllInvoices(Status status, Pageable pageable);
 InvoiceResponseDTO getInvoiceById(Long id);
 InvoiceResponseDTO updateInvoice(Long id,InvoiceRequestDTO invoiceRequestDTO);
 void deleteInvoice(Long id);
 InvoiceResponseDTO updateStatus(Long id, Status newStatus);
}
