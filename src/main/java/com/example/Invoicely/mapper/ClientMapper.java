package com.example.Invoicely.mapper;

import com.example.Invoicely.DTO.ClientRequestDTO;
import com.example.Invoicely.DTO.ClientResponseDTO;
import com.example.Invoicely.model.Client;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface ClientMapper {

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Client toEntity(ClientRequestDTO clientRequestDTO);

    ClientResponseDTO toResponse(Client client);
}
