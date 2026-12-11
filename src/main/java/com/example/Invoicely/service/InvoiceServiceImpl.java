package com.example.Invoicely.service;

import com.example.Invoicely.DTO.InvoiceItemRequestDTO;
import com.example.Invoicely.DTO.InvoiceRequestDTO;
import com.example.Invoicely.DTO.InvoiceResponseDTO;
import com.example.Invoicely.enums.Status;
import com.example.Invoicely.exception.BadRequestException;
import com.example.Invoicely.exception.ResourceNotFoundException;
import com.example.Invoicely.mapper.InvoiceMapper;
import com.example.Invoicely.model.Client;
import com.example.Invoicely.model.Invoice;
import com.example.Invoicely.model.InvoiceItem;
import com.example.Invoicely.model.User;
import com.example.Invoicely.repository.ClientRepository;
import com.example.Invoicely.repository.InvoiceRepository;
import com.example.Invoicely.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService {
    private final InvoiceRepository invoiceRepository;
    private final ClientRepository clientRepository;
    private final InvoiceMapper invoiceMapper;
    private final CurrentUser currentUser;

    @Transactional
    @Override
    public InvoiceResponseDTO createInvoice(InvoiceRequestDTO dto) {
        validateDates(dto);

        // 1. Get logged-in user
        User user = currentUser.get();

        // 2. Find client (must belong to this user)
        Client client = clientRepository.findByIdAndUserId(dto.getClientId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", dto.getClientId()));

        // 3. Convert DTO -> Invoice
        Invoice invoice = invoiceMapper.toEntity(dto);

        // Make sure items list is initialized
        if (invoice.getItems() == null) {
            invoice.setItems(new ArrayList<>());
        }

        // 4. Set relationships and default status
        invoice.setUser(user);
        invoice.setClient(client);
        invoice.setStatus(Status.DRAFT);
        invoice.setInvoiceNumber(generateInvoiceNumber());

        // 5. Add items
        if (dto.getItems() != null) {
            for (InvoiceItemRequestDTO itemDTO : dto.getItems()) {
                InvoiceItem item = new InvoiceItem();
                item.setDescription(itemDTO.getDescription());
                item.setQuantity(itemDTO.getQuantity());
                item.setUnitPrice(itemDTO.getUnitPrice());
                item.calculateLineTotal();      // quantity x unit price
                item.setInvoice(invoice);       // item knows its invoice
                invoice.getItems().add(item);   // invoice knows its item
            }
        }

        // 6. Calculate subtotal, discount, tax and total
        invoice.recalculateTotals();

        // 7. Save and return
        Invoice savedInvoice = invoiceRepository.save(invoice);
        return invoiceMapper.toResponse(savedInvoice);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<InvoiceResponseDTO> getAllInvoices(Status status, Pageable pageable) {
        Long userId = currentUser.get().getId();
        Page<Invoice> invoices;

        if (status == null) {
            invoices = invoiceRepository.findByUserId(userId, pageable);
        } else {
            invoices = invoiceRepository.findByUserIdAndStatus(userId, status, pageable);
        }

        return invoices.map(invoiceMapper::toResponse);
    }

    @Transactional(readOnly = true)
    @Override
    public InvoiceResponseDTO getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findByIdAndUserId(id, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));
        return invoiceMapper.toResponse(invoice);
    }

    @Transactional
    @Override
    public InvoiceResponseDTO updateInvoice(Long id, InvoiceRequestDTO dto) {
        // 1. Find the existing invoice (must be yours)
        User user = currentUser.get();
        Invoice invoice = invoiceRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));

        checkDraft(invoice);

        // 2. Find client (must be yours)
        Client client = clientRepository.findByIdAndUserId(dto.getClientId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", dto.getClientId()));

        // 3. Update invoice details
        invoice.setIssueDate(dto.getIssueDate());
        invoice.setDueDate(dto.getDueDate());
        invoice.setDiscount(dto.getDiscount());
        invoice.setTaxRate(dto.getTaxRate());
        invoice.setNotes(dto.getNotes());
        invoice.setClient(client);

        // 4. Remove old items
        invoice.getItems().clear();

        // 5. Add updated items
        if (dto.getItems() != null) {
            for (InvoiceItemRequestDTO itemDTO : dto.getItems()) {
                InvoiceItem item = new InvoiceItem();
                item.setDescription(itemDTO.getDescription());
                item.setQuantity(itemDTO.getQuantity());
                item.setUnitPrice(itemDTO.getUnitPrice());
                item.calculateLineTotal();
                item.setInvoice(invoice);
                invoice.getItems().add(item);
            }
        }

        // 6. Calculate subtotal, discount, tax and total
        invoice.recalculateTotals();

        // 7. Save and return
        Invoice updatedInvoice = invoiceRepository.save(invoice);
        return invoiceMapper.toResponse(updatedInvoice);
    }

    @Transactional
    @Override
    public void deleteInvoice(Long id) {
        Invoice invoice = invoiceRepository.findByIdAndUserId(id, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));
        checkDraft(invoice);
        invoiceRepository.delete(invoice);
    }

    // Change the status of an invoice (Fix 8a)
    @Transactional
    @Override
    public InvoiceResponseDTO updateStatus(Long id, Status newStatus) {
        Invoice invoice = invoiceRepository.findByIdAndUserId(id, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));

        if (!isValidTransition(invoice.getStatus(), newStatus)) {
            throw new BadRequestException(
                    "Cannot change status from " + invoice.getStatus() + " to " + newStatus);
        }

        invoice.setStatus(newStatus);
        return invoiceMapper.toResponse(invoiceRepository.save(invoice));
    }

    private void validateDates(InvoiceRequestDTO dto) {
        if (dto.getDueDate().isBefore(dto.getIssueDate())) {
            throw new BadRequestException("Due date cannot be before issue date");
        }
    }

    // Creates numbers like INV-0001, INV-0002 ...
    private String generateInvoiceNumber() {
        long next = invoiceRepository.count() + 1;
        String number = String.format("INV-%04d", next);

        // if this number is already used (old data or deleted invoices), try the next one
        while (invoiceRepository.existsByInvoiceNumber(number)) {
            next++;
            number = String.format("INV-%04d", next);
        }
        return number;
    }
    // Only DRAFT invoices can be edited or deleted
    private void checkDraft(Invoice invoice) {
        if (invoice.getStatus() != Status.DRAFT) {
            throw new BadRequestException("Only DRAFT invoices can be changed. This invoice is " + invoice.getStatus());
        }
    }

    // Which status can move to which
    private boolean isValidTransition(Status current, Status next) {
        switch (current) {
            case DRAFT:
                return next == Status.SENT || next == Status.CANCELLED;
            case SENT:
                return next == Status.PAID || next == Status.OVERDUE || next == Status.CANCELLED;
            case OVERDUE:
                return next == Status.PAID || next == Status.CANCELLED;
            default:
                return false; // PAID and CANCELLED are final
        }
    }
}