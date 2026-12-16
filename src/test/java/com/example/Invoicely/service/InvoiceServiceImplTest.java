package com.example.Invoicely.service;

import com.example.Invoicely.DTO.InvoiceRequestDTO;
import com.example.Invoicely.enums.Status;
import com.example.Invoicely.exception.BadRequestException;
import com.example.Invoicely.exception.ResourceNotFoundException;
import com.example.Invoicely.mapper.InvoiceMapper;
import com.example.Invoicely.model.Invoice;
import com.example.Invoicely.model.User;
import com.example.Invoicely.repository.ClientRepository;
import com.example.Invoicely.repository.InvoiceRepository;
import com.example.Invoicely.security.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.example.Invoicely.DTO.InvoiceRequestDTO;
import com.example.Invoicely.DTO.InvoiceResponseDTO;
import com.example.Invoicely.model.Client;
import java.time.LocalDate;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InvoiceServiceImplTest {

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private InvoiceMapper invoiceMapper;

    @Mock
    private CurrentUser currentUser;

    @InjectMocks
    private InvoiceServiceImpl invoiceService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
    }

    @Test
    void updateStatus_draftToSent_shouldWork() {
        // Arrange
        Invoice invoice = new Invoice();
        invoice.setStatus(Status.DRAFT);

        when(currentUser.get()).thenReturn(user);
        when(invoiceRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(invoice));
        when(invoiceRepository.save(invoice)).thenReturn(invoice);

        // Act
        invoiceService.updateStatus(10L, Status.SENT);

        // Assert
        assertEquals(Status.SENT, invoice.getStatus());
    }

    @Test
    void updateStatus_paidToSent_shouldThrowBadRequest() {
        // Arrange: PAID is a final status
        Invoice invoice = new Invoice();
        invoice.setStatus(Status.PAID);

        when(currentUser.get()).thenReturn(user);
        when(invoiceRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(invoice));

        // Act + Assert
        assertThrows(BadRequestException.class,
                () -> invoiceService.updateStatus(10L, Status.SENT));

        // the invoice must not be saved
        verify(invoiceRepository, never()).save(any());
    }

    @Test
    void updateStatus_invoiceNotFound_shouldThrowNotFound() {
        // Arrange: repository finds nothing
        when(currentUser.get()).thenReturn(user);
        when(invoiceRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(ResourceNotFoundException.class,
                () -> invoiceService.updateStatus(99L, Status.SENT));
    }

    @Test
    void createInvoice_dueBeforeIssue_shouldThrowBadRequest(){
        InvoiceRequestDTO dto = new InvoiceRequestDTO();
        dto.setIssueDate(LocalDate.of(2026,12,10));
        dto.setDueDate(LocalDate.of(2026,12,1));

        assertThrows(BadRequestException.class,()-> invoiceService.createInvoice(dto));

        verify(invoiceRepository,never()).save(any());
    }

    @Test
    void createInvoice_clientNotFound_shouldThrowNotFound(){
        InvoiceRequestDTO dto = new InvoiceRequestDTO();
        dto.setIssueDate(LocalDate.of(2026,12,1));
        dto.setDueDate(LocalDate.of(2026,12,10));
        dto.setClientId(5L);

        when(currentUser.get()).thenReturn(user);
        when(clientRepository.findByIdAndUserId(5L,1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                ()-> invoiceService.createInvoice(dto));

        verify(invoiceRepository,never()).save(any());
    }

    @Test
    void createInvoice_validRequest_shouldCreateDraft(){
        InvoiceRequestDTO dto= new InvoiceRequestDTO();
        dto.setIssueDate(LocalDate.of(2026,12,1));
        dto.setDueDate(LocalDate.of(2026,12,10));
        dto.setClientId(5L);

        Invoice invoice = new Invoice();

        when(currentUser.get()).thenReturn(user);
        when(clientRepository.findByIdAndUserId(5L,1L)).thenReturn(Optional.of(new Client()));
        when(invoiceMapper.toEntity(dto)).thenReturn(invoice);
        when(invoiceRepository.count()).thenReturn(0L);
        when(invoiceRepository.save(invoice)).thenReturn(invoice);

        invoiceService.createInvoice(dto);

        assertEquals(Status.DRAFT, invoice.getStatus());
        assertEquals("INV-0001", invoice.getInvoiceNumber());
        assertEquals(user, invoice.getUser());
    }

    @Test
    void getInvoiceById_found_shouldReturnInvoice() {
        Invoice invoice = new Invoice();
        InvoiceResponseDTO response = new InvoiceResponseDTO();

        when(currentUser.get()).thenReturn(user);
        when(invoiceRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(invoice));
        when(invoiceMapper.toResponse(invoice)).thenReturn(response);

        InvoiceResponseDTO result = invoiceService.getInvoiceById(10L);

        assertEquals(response, result);
    }

    @Test
    void getInvoiceById_notFound_shouldThrowNotFound() {
        when(currentUser.get()).thenReturn(user);
        when(invoiceRepository.findByIdAndUserId(99L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> invoiceService.getInvoiceById(99L));
    }
}