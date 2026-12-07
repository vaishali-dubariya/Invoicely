package com.example.Invoicely.service;

import com.example.Invoicely.DTO.ClientRequestDTO;
import com.example.Invoicely.DTO.ClientResponseDTO;
import com.example.Invoicely.exception.ResourceNotFoundException;
import com.example.Invoicely.mapper.ClientMapper;
import com.example.Invoicely.model.Client;
import com.example.Invoicely.repository.ClientRepository;
import com.example.Invoicely.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final CurrentUser currentUser;

    @Override
    public ClientResponseDTO createClient(ClientRequestDTO clientRequestDTO) {
        Client client = clientMapper.toEntity(clientRequestDTO);
        client.setUser(currentUser.get());

        Client savedClient = clientRepository.save(client);
        return clientMapper.toResponse(savedClient);
    }

    @Override
    public ClientResponseDTO getClientById(Long id) {
        Client client = clientRepository.findByIdAndUserId(id, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
        return clientMapper.toResponse(client);
    }

    @Override
    public List<ClientResponseDTO> getAllClients() {
        List<Client> clients = clientRepository.findByUserId(currentUser.get().getId());

        return clients.stream()
                .map(clientMapper::toResponse)
                .toList();
    }

    @Override
    public ClientResponseDTO updateClient(Long id, ClientRequestDTO clientRequestDTO) {
        Client client = clientRepository.findByIdAndUserId(id, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));

        client.setName(clientRequestDTO.getName());
        client.setEmail(clientRequestDTO.getEmail());
        client.setAddress(clientRequestDTO.getAddress());
        client.setPhoneNumber(clientRequestDTO.getPhoneNumber());

        Client updatedClient = clientRepository.save(client);
        return clientMapper.toResponse(updatedClient);
    }

    @Override
    public void deleteClient(Long id) {
        Client client = clientRepository.findByIdAndUserId(id, currentUser.get().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
        clientRepository.delete(client);
    }
}