package com.example.Invoicely.service;

import com.example.Invoicely.DTO.InvoiceItemRequestDTO;
import com.example.Invoicely.DTO.InvoiceRequestDTO;
import com.example.Invoicely.DTO.InvoiceResponseDTO;
import com.example.Invoicely.enums.Status;
import com.example.Invoicely.exception.BadRequestException;
import com.example.Invoicely.exception.ConflictException;
import com.example.Invoicely.exception.ResourceNotFoundException;
import com.example.Invoicely.mapper.InvoiceMapper;
import com.example.Invoicely.model.Client;
import com.example.Invoicely.model.Invoice;
import com.example.Invoicely.model.InvoiceItem;
import com.example.Invoicely.model.User;
import com.example.Invoicely.repository.ClientRepository;
import com.example.Invoicely.repository.InvoiceRepository;
import com.example.Invoicely.security.CurrentUser;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
        if (invoiceRepository.existsByInvoiceNumber(dto.getInvoiceNumber())) {
            throw new ConflictException("Invoice number already exists");
        }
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

        // 4. Set relationships
        invoice.setUser(user);
        invoice.setClient(client);

        // 5. Default status
        invoice.setStatus(Status.DRAFT);

        // 6. Calculate invoice items
        BigDecimal subtotal = BigDecimal.ZERO;

        if (dto.getItems() != null) {
            for (InvoiceItemRequestDTO itemDTO : dto.getItems()) {
                InvoiceItem item = new InvoiceItem();

                item.setDescription(itemDTO.getDescription());
                item.setQuantity(itemDTO.getQuantity());
                item.setUnitPrice(itemDTO.getUnitPrice());

                // quantity x unit price
                BigDecimal lineTotal = itemDTO.getUnitPrice()
                        .multiply(BigDecimal.valueOf(itemDTO.getQuantity()));

                item.setLineTotal(lineTotal);

                // Connect item -> invoice
                item.setInvoice(invoice);

                invoice.getItems().add(item);

                subtotal = subtotal.add(lineTotal);
            }
        }
        // 7. Set subtotal
        invoice.setSubtotal(subtotal);

        // 8. Discount
        BigDecimal discount = dto.getDiscount() != null
                ? dto.getDiscount()
                : BigDecimal.ZERO;

        BigDecimal taxableAmount = subtotal.subtract(discount);

        // Prevent negative taxable amount
        if (taxableAmount.compareTo(BigDecimal.ZERO) < 0) {
            taxableAmount = BigDecimal.ZERO;
        }

        // 9. Tax
        BigDecimal taxRate = dto.getTaxRate() != null
                ? dto.getTaxRate()
                : BigDecimal.ZERO;

        BigDecimal taxAmount = taxableAmount
                .multiply(taxRate)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        // 10. Total
        BigDecimal totalAmount = taxableAmount.add(taxAmount);

        invoice.setTotalAmount(totalAmount);

        // 11. Save invoice
        Invoice savedInvoice = invoiceRepository.save(invoice);

        // 12. Entity -> ResponseDTO
        return invoiceMapper.toResponse(savedInvoice);
    }

    @Override
    public List<InvoiceResponseDTO> getAllInvoices() {
        List<Invoice> invoices = invoiceRepository.findByUserId(currentUser.get().getId());
        return invoices.stream()
                .map(invoiceMapper::toResponse)
                .toList();
    }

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
        invoice.setInvoiceNumber(dto.getInvoiceNumber());
        invoice.setIssueDate(dto.getIssueDate());
        invoice.setDueDate(dto.getDueDate());
        invoice.setDiscount(dto.getDiscount());
        invoice.setTaxRate(dto.getTaxRate());
        invoice.setNotes(dto.getNotes());
        invoice.setClient(client);

        // 4. Remove old items
        invoice.getItems().clear();

        // 5. Add updated items and calculate subtotal
        BigDecimal subtotal = BigDecimal.ZERO;
        if (dto.getItems() != null) {
            for (InvoiceItemRequestDTO itemDTO : dto.getItems()) {
                InvoiceItem item = new InvoiceItem();

                item.setDescription(itemDTO.getDescription());
                item.setQuantity(itemDTO.getQuantity());
                item.setUnitPrice(itemDTO.getUnitPrice());

                BigDecimal lineTotal = itemDTO.getUnitPrice()
                        .multiply(BigDecimal.valueOf(itemDTO.getQuantity()));

                item.setLineTotal(lineTotal);

                item.setInvoice(invoice);

                invoice.getItems().add(item);

                subtotal = subtotal.add(lineTotal);
            }
        }

        // 6. Set subtotal
        invoice.setSubtotal(subtotal);

        // 7. Discount
        BigDecimal discount = dto.getDiscount() != null
                ? dto.getDiscount()
                : BigDecimal.ZERO;

        invoice.setDiscount(discount);

        BigDecimal taxableAmount = subtotal.subtract(discount);

        // Prevent negative taxable amount
        if (taxableAmount.compareTo(BigDecimal.ZERO) < 0) {
            taxableAmount = BigDecimal.ZERO;
        }

        // 8. Tax
        BigDecimal taxRate = dto.getTaxRate() != null
                ? dto.getTaxRate()
                : BigDecimal.ZERO;

        invoice.setTaxRate(taxRate);

        BigDecimal taxAmount = taxableAmount
                .multiply(taxRate)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        // 9. Total
        BigDecimal totalAmount = taxableAmount.add(taxAmount);

        invoice.setTotalAmount(totalAmount);

        // 10. Save
        Invoice updatedInvoice = invoiceRepository.save(invoice);

        // 11. Convert to response DTO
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