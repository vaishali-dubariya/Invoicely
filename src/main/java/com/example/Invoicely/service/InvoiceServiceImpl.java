package com.example.Invoicely.service;

import com.example.Invoicely.DTO.InvoiceItemRequestDTO;
import com.example.Invoicely.DTO.InvoiceRequestDTO;
import com.example.Invoicely.DTO.InvoiceResponseDTO;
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
import com.example.Invoicely.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InvoiceServiceImpl implements InvoiceService{
    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final InvoiceMapper invoiceMapper;

    @Transactional
    @Override
    public InvoiceResponseDTO createInvoice(InvoiceRequestDTO dto){
        validateDates(dto);
        if (invoiceRepository.existsByInvoiceNumber(dto.getInvoiceNumber())) {
            throw new ConflictException("Invoice number already exists");
        }
        //1.Find user
        User user=userRepository.findById(dto.getUserId())
                .orElseThrow(()->new ResourceNotFoundException("User", dto.getUserId()));

        //2.Find client
        Client client=clientRepository.findById(dto.getClientId()).
                orElseThrow(()->new ResourceNotFoundException("Client", dto.getClientId()));

        // 3. Convert DTO → Invoice
        Invoice invoice = invoiceMapper.toEntity(dto);

// Make sure items list is initialized
        if (invoice.getItems() == null) {
            invoice.setItems(new ArrayList<>());
        }

        //4.Set relationships
        invoice.setUser(user);
        invoice.setClient(client);

        //5.Default status
        invoice.setStatus(com.example.Invoicely.enums.Status.DRAFT);

        //6.calculate invoice items
        BigDecimal subtotal=BigDecimal.ZERO;

        if(dto.getItems()!= null){
            for(InvoiceItemRequestDTO itemDTO:dto.getItems()){
                InvoiceItem item= new InvoiceItem();

                item.setDescription(itemDTO.getDescription());
                item.setQuantity(itemDTO.getQuantity());
                item.setUnitPrice(itemDTO.getUnitPrice());

                //quantity x unit price
                BigDecimal lineTotal=itemDTO.getUnitPrice()
                        .multiply(BigDecimal.valueOf(itemDTO.getQuantity()));

                item.setLineTotal(lineTotal);

                //Connect item->invoice
                item.setInvoice(invoice);

                invoice.getItems().add(item);

                subtotal=subtotal.add(lineTotal);
            }
        }
        //7.set subtotal
        invoice.setSubtotal(subtotal);

        //8.Discount
        BigDecimal discount=dto.getDiscount() != null
                ?dto.getDiscount()
                :BigDecimal.ZERO;

        BigDecimal taxableAmount= subtotal.subtract(discount);

        //Prevent negative taxable amount
        if(taxableAmount.compareTo(BigDecimal.ZERO)<0){
            taxableAmount=BigDecimal.ZERO;
        }

        //9. Tax
        BigDecimal taxRate = dto.getTaxRate() != null
                ? dto.getTaxRate()
                : BigDecimal.ZERO;

        BigDecimal taxAmount = taxableAmount
                .multiply(taxRate)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

//10. Total
        BigDecimal totalAmount = taxableAmount.add(taxAmount);

        invoice.setTotalAmount(totalAmount);

        //11.Save invoice
        Invoice savedInvoice= invoiceRepository.save(invoice);

        //12.Entity->ResponseDTO
        return invoiceMapper.toResponse(savedInvoice);
    }
    @Override
    public List<InvoiceResponseDTO> getAllInvoices(){
        List<Invoice> invoices= invoiceRepository.findAll();
        return invoices.stream()
                .map(invoiceMapper::toResponse)
                .toList();
    }
    @Override
    public InvoiceResponseDTO getInvoiceById(Long id) {
        Invoice invoice=invoiceRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Invoice", id));
        return invoiceMapper.toResponse(invoice);
    }

    @Override
    public List<InvoiceResponseDTO> getInvoicesByUser(Long userId) {

        List<Invoice> invoices = invoiceRepository.findByUserId(userId);

        return invoices.stream()
                .map(invoiceMapper::toResponse)
                .toList();
    }

    @Transactional
    @Override
    public InvoiceResponseDTO updateInvoice(Long id, InvoiceRequestDTO dto) {
        //1.Find the existing invoice
        Invoice invoice=invoiceRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Invoice", id));
        //2.find user
        User user=userRepository.findById(dto.getUserId())
                .orElseThrow(()->new ResourceNotFoundException("User", dto.getUserId()));
        //3.find client
        Client client= clientRepository.findById(dto.getClientId())
                .orElseThrow(()->new ResourceNotFoundException("Client", dto.getClientId()));
        //4.update invoice details
        invoice.setInvoiceNumber(dto.getInvoiceNumber());
        invoice.setIssueDate(dto.getIssueDate());
        invoice.setDueDate(dto.getDueDate());
        invoice.setDiscount(dto.getDiscount());
        invoice.setTaxRate(dto.getTaxRate());
        invoice.setNotes(dto.getNotes());

        invoice.setUser(user);
        invoice.setClient(client);

        //5.Remove old items
        invoice.getItems().clear();

        //6.Add updated items and calculate subtotal
        BigDecimal subtotal=BigDecimal.ZERO;
        if(dto.getItems()!=null){
            for(InvoiceItemRequestDTO itemDTO:dto.getItems()){
                InvoiceItem item= new InvoiceItem();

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

        // 7. Set subtotal
        invoice.setSubtotal(subtotal);

        // 8. Discount
        BigDecimal discount = dto.getDiscount() != null
                ? dto.getDiscount()
                : BigDecimal.ZERO;

        invoice.setDiscount(discount);

        BigDecimal taxableAmount = subtotal.subtract(discount);

// Prevent negative taxable amount
        if (taxableAmount.compareTo(BigDecimal.ZERO) < 0) {
            taxableAmount = BigDecimal.ZERO;
        }

// 9. Tax
        BigDecimal taxRate = dto.getTaxRate() != null
                ? dto.getTaxRate()
                : BigDecimal.ZERO;

        invoice.setTaxRate(taxRate);

        BigDecimal taxAmount = taxableAmount
                .multiply(taxRate)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

// 10. Total
        BigDecimal totalAmount = taxableAmount.add(taxAmount);

        invoice.setTotalAmount(totalAmount);

        // 11. Save
        Invoice updatedInvoice = invoiceRepository.save(invoice);

        // 12. Convert to response DTO
        return invoiceMapper.toResponse(updatedInvoice);
    }

    @Transactional
    @Override
    public void deleteInvoice(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));
        invoiceRepository.delete(invoice);
    }
    private void validateDates(InvoiceRequestDTO dto) {
        if (dto.getDueDate().isBefore(dto.getIssueDate())) {
            throw new BadRequestException("Due date cannot be before issue date");
        }
    }
}
