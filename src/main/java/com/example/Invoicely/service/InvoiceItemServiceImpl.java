
package com.example.Invoicely.service;

import com.example.Invoicely.DTO.InvoiceItemRequestDTO;
import com.example.Invoicely.DTO.InvoiceItemResponseDTO;
import com.example.Invoicely.mapper.InvoiceItemMapper;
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

import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceItemServiceImpl implements InvoiceItemService {

    private final InvoiceItemRepository invoiceItemRepository;
    private final InvoiceRepository invoiceRepository;
    private final CurrentUser currentUser;
    private final InvoiceItemMapper invoiceItemMapper;

    // Add item to invoice
    @Override
    @Transactional
    public InvoiceItemResponseDTO addItem(Long invoiceId, InvoiceItemRequestDTO dto) {

        Invoice invoice = invoiceRepository.findByIdAndUserId(invoiceId, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", invoiceId));

        checkDraft(invoice);
        InvoiceItem item = new InvoiceItem();

        item.setDescription(dto.getDescription());
        item.setQuantity(dto.getQuantity());
        item.setUnitPrice(dto.getUnitPrice());

        item.calculateLineTotal();
        item.setInvoice(invoice);

        InvoiceItem savedItem = invoiceItemRepository.save(item);

        invoice.getItems().add(savedItem);

        invoice.recalculateTotals();

        return invoiceItemMapper.toResponse(savedItem);
    }

    // Get all items of an invoice
    @Override
    public List<InvoiceItemResponseDTO> getItemsByInvoice(Long invoiceId) {
        // check the invoice is yours (also gives 404 if it does not exist)
        invoiceRepository.findByIdAndUserId(invoiceId, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", invoiceId));

        return invoiceItemRepository.findByInvoiceId(invoiceId).stream()
                .map(invoiceItemMapper::toResponse)
                .toList();
    }
    // Get item by ID
    @Override
    public InvoiceItemResponseDTO getItemById(Long id) {
        InvoiceItem item = invoiceItemRepository.findByIdAndInvoiceUserId(id, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice item", id));
        return invoiceItemMapper.toResponse(item);
    }

    // Update item
    @Override
    @Transactional
    public InvoiceItemResponseDTO updateItem(Long id, InvoiceItemRequestDTO dto) {

        InvoiceItem item = invoiceItemRepository.findByIdAndInvoiceUserId(id, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Invoice item", id));

        Invoice invoice = item.getInvoice();
        checkDraft(invoice);

        item.setDescription(dto.getDescription());
        item.setQuantity(dto.getQuantity());
        item.setUnitPrice(dto.getUnitPrice());

        item.calculateLineTotal();

        InvoiceItem updatedItem = invoiceItemRepository.save(item);

        invoice.recalculateTotals();

        return invoiceItemMapper.toResponse(updatedItem);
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

        invoice.recalculateTotals();
    }

    // Items can only be changed while the invoice is DRAFT
    private void checkDraft(Invoice invoice) {
        if (invoice.getStatus() != Status.DRAFT) {
            throw new BadRequestException("Only DRAFT invoices can be changed. This invoice is " + invoice.getStatus());
        }
    }
}
