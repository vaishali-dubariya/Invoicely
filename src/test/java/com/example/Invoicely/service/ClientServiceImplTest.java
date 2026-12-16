package com.example.Invoicely.service;

import com.example.Invoicely.exception.ResourceNotFoundException;
import com.example.Invoicely.mapper.ClientMapper;
import com.example.Invoicely.model.Client;
import com.example.Invoicely.model.User;
import com.example.Invoicely.repository.ClientRepository;
import com.example.Invoicely.security.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Currency;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ClientMapper clientMapper;

    @Mock
    private CurrentUser currentUser;

    @InjectMocks
    private ClientServiceImpl clientService;

    @BeforeEach
    void setUp(){
        User user = new User();
        user.setId(1L);
        when(currentUser.get()).thenReturn(user);
    }

    @Test
    void getClientById_notFound_shouldThrowNotFound(){
        when(clientRepository.findByIdAndUserId(99L,1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                ()->clientService.getClientById(99L));
    }

    @Test
    void deleteClient_found_shouldDelete(){
        Client client = new Client();
        when(clientRepository.findByIdAndUserId(5L,1L)).thenReturn(Optional.of(client));

        clientService.deleteClient(5L);
        verify(clientRepository).delete(client);
    }
}
