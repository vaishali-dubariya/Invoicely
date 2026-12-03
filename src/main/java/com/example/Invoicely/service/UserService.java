package com.example.Invoicely.service;

import com.example.Invoicely.DTO.UserRequestDTO;
import com.example.Invoicely.DTO.UserResponseDTO;
import com.example.Invoicely.model.User;

import java.util.List;

public interface UserService {
    UserResponseDTO createUser(UserRequestDTO userRequestDTO);
    UserResponseDTO getUserById(Long id);
    List<UserResponseDTO> getAllUsers();
    UserResponseDTO updateUser(Long id,UserRequestDTO userRequestDTO);
    void deleteUser(Long id);
}
