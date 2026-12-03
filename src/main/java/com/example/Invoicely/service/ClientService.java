package com.example.Invoicely.service;

import com.example.Invoicely.DTO.ClientRequestDTO;
import com.example.Invoicely.DTO.ClientResponseDTO;

import java.util.List;

public interface ClientService {
    ClientResponseDTO createClient(ClientRequestDTO clientRequestDTO);

    ClientResponseDTO getClientById(Long id);

    List<ClientResponseDTO> getAllClients();

    ClientResponseDTO updateClient(Long id,ClientRequestDTO clientRequestDTO);

    void deleteClient(Long id);
}
