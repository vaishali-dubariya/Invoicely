package com.example.Invoicely.mapper;

import com.example.Invoicely.DTO.UserRequestDTO;
import com.example.Invoicely.DTO.UserResponseDTO;
import com.example.Invoicely.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toEntity(UserRequestDTO dto);
    UserResponseDTO toResponse(User user);
}
