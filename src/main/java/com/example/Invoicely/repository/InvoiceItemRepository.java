package com.example.Invoicely.repository;

import com.example.Invoicely.model.InvoiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItem,Long> {
    List<InvoiceItem> findByInvoiceId(Long invoiceId);
    Optional<InvoiceItem> findByIdAndInvoiceUserId(Long id, Long userId);
}
