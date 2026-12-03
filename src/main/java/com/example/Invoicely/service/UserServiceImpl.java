package com.example.Invoicely.service;

import com.example.Invoicely.DTO.UserRequestDTO;
import com.example.Invoicely.DTO.UserResponseDTO;
import com.example.Invoicely.exception.ConflictException;
import com.example.Invoicely.exception.ResourceNotFoundException;
import com.example.Invoicely.mapper.UserMapper;
import com.example.Invoicely.model.User;
import com.example.Invoicely.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserResponseDTO createUser(UserRequestDTO userRequestDTO) {
        if (userRepository.existsByEmail(userRequestDTO.getEmail())) {
            throw new ConflictException("Email already registered");
        }
        User user = userMapper.toEntity(userRequestDTO);
        user.setPassword(passwordEncoder.encode(userRequestDTO.getPassword()));

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    @Override
    public UserResponseDTO getUserById(Long id){
        User user=userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return userMapper.toResponse(user);
    }
    @Override
    public List<UserResponseDTO> getAllUsers(){
        List<User> users=userRepository.findAll();
        return users.stream()
                .map(userMapper::toResponse)
                .toList();
    }
    @Override
    public UserResponseDTO updateUser(Long id,UserRequestDTO userRequestDTO){
        User user=userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        if (!user.getEmail().equals(userRequestDTO.getEmail())
                && userRepository.existsByEmail(userRequestDTO.getEmail())) {
            throw new ConflictException("Email already registered");
        }

        user.setName(userRequestDTO.getName());
        user.setEmail(userRequestDTO.getEmail());
        user.setPassword(passwordEncoder.encode(userRequestDTO.getPassword()));
        user.setRole(userRequestDTO.getRole());

        User updatedUser=userRepository.save(user);
        return userMapper.toResponse(updatedUser);
    }
    @Override
    public void deleteUser(Long id){
        User user=userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        userRepository.delete(user);
    }
}
