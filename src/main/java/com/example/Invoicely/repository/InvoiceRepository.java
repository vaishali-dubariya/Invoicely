package com.example.Invoicely.repository;

import com.example.Invoicely.enums.Status;
import com.example.Invoicely.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice,Long> {
    // Every invoice list view must be scoped to the logged-in user
    List<Invoice> findByUserId(Long userId);

    Optional<Invoice> findByIdAndUserId(Long id, Long userId);

    // For "view all invoices for this client" (e.g., client detail page)
    List<Invoice> findByClientId(Long clientId);

    // For dashboard filtering (e.g., "show all overdue invoices")
    List<Invoice> findByUserIdAndStatus(Long userId, Status status);

    // For looking up a specific invoice by its human-readable number
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    boolean existsByInvoiceNumber(String invoiceNumber);

    // Paged versions for the invoice list
    Page<Invoice> findByUserId(Long userId, Pageable pageable);

    Page<Invoice> findByUserIdAndStatus(Long userId, Status status, Pageable pageable);
}
