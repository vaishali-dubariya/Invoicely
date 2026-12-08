
package com.example.Invoicely.service;

import com.example.Invoicely.DTO.InvoiceItemRequestDTO;
import com.example.Invoicely.DTO.InvoiceResponseDTO;
import com.example.Invoicely.enums.Status;
import com.example.Invoicely.exception.BadRequestException;
import com.example.Invoicely.exception.ResourceNotFoundException;
import com.example.Invoicely.model.Invoice;
import com.example.Invoicely.model.InvoiceItem;
import com.example.Invoicely.repository.InvoiceItemRepository;
import com.example.Invoicely.repository.InvoiceRepository;
import com.example.Invoicely.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceItemServiceImpl implements InvoiceItemService {

    private final InvoiceItemRepository invoiceItemRepository;
    private final InvoiceRepository invoiceRepository;
    private final CurrentUser currentUser;

    // Add item to invoice
    @Override
    @Transactional
    public InvoiceItem addItem(Long invoiceId, InvoiceItemRequestDTO dto) {

        Invoice invoice = invoiceRepository.findByIdAndUserId(invoiceId, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", invoiceId));

        checkDraft(invoice);
        InvoiceItem item = new InvoiceItem();

        item.setDescription(dto.getDescription());
        item.setQuantity(dto.getQuantity());
        item.setUnitPrice(dto.getUnitPrice());

        BigDecimal lineTotal = dto.getUnitPrice()
                .multiply(BigDecimal.valueOf(dto.getQuantity()));

        item.setLineTotal(lineTotal);
        item.setInvoice(invoice);

        InvoiceItem savedItem = invoiceItemRepository.save(item);

        invoice.getItems().add(savedItem);

        recalculateInvoiceTotals(invoice);

        return savedItem;
    }

    // Get all items of an invoice
    @Override
    public List<InvoiceItem> getItemsByInvoice(Long invoiceId) {
        // check the invoice is yours (also gives 404 if it does not exist)
        invoiceRepository.findByIdAndUserId(invoiceId, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", invoiceId));

        return invoiceItemRepository.findByInvoiceId(invoiceId);
    }

    // Get item by ID
    @Override
    public InvoiceItem getItemById(Long id) {
        return invoiceItemRepository.findByIdAndInvoiceUserId(id, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice item", id));
    }

    // Update item
    @Override
    @Transactional
    public InvoiceItem updateItem(Long id, InvoiceItemRequestDTO dto) {

        InvoiceItem item = invoiceItemRepository.findByIdAndInvoiceUserId(id, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice item", id));

        Invoice invoice = item.getInvoice();
        checkDraft(invoice);

        item.setDescription(dto.getDescription());
        item.setQuantity(dto.getQuantity());
        item.setUnitPrice(dto.getUnitPrice());

        BigDecimal lineTotal = dto.getUnitPrice()
                .multiply(BigDecimal.valueOf(dto.getQuantity()));

        item.setLineTotal(lineTotal);

        InvoiceItem updatedItem = invoiceItemRepository.save(item);

        recalculateInvoiceTotals(invoice);

        return updatedItem;
    }

    // Delete item
    @Override
    @Transactional
    public void deleteItem(Long id) {

        InvoiceItem item = invoiceItemRepository.findByIdAndInvoiceUserId(id, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice item", id));

        Invoice invoice = item.getInvoice();
        checkDraft(invoice);

        invoiceItemRepository.delete(item);
        invoice.getItems().remove(item);

        recalculateInvoiceTotals(invoice);
    }

    // Automatically recalculate invoice totals
    private void recalculateInvoiceTotals(Invoice invoice) {

        // 1. Calculate subtotal
        BigDecimal subtotal = BigDecimal.ZERO;

        for (InvoiceItem item : invoice.getItems()) {
            subtotal = subtotal.add(item.getLineTotal());
        }

        invoice.setSubtotal(subtotal);

        // 2. Get discount
        BigDecimal discount = invoice.getDiscount() != null
                ? invoice.getDiscount()
                : BigDecimal.ZERO;

        // 3. Calculate taxable amount
        BigDecimal taxableAmount = subtotal.subtract(discount);

        if (taxableAmount.compareTo(BigDecimal.ZERO) < 0) {
            taxableAmount = BigDecimal.ZERO;
        }

        // 4. Get tax rate
        BigDecimal taxRate = invoice.getTaxRate() != null
                ? invoice.getTaxRate()
                : BigDecimal.ZERO;

        // 5. Calculate tax
        BigDecimal taxAmount = taxableAmount
                .multiply(taxRate)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        // 6. Calculate final total
        BigDecimal totalAmount = taxableAmount.add(taxAmount);

        invoice.setTotalAmount(totalAmount);

        // 7. Save updated invoice
        invoiceRepository.save(invoice);
    }
    // Items can only be changed while the invoice is DRAFT
    private void checkDraft(Invoice invoice) {
        if (invoice.getStatus() != Status.DRAFT) {
            throw new BadRequestException("Only DRAFT invoices can be changed. This invoice is " + invoice.getStatus());
        }
    }
}
