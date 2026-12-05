package com.example.Invoicely.service;

import com.example.Invoicely.DTO.AuthResponseDTO;
import com.example.Invoicely.DTO.LoginRequestDTO;
import com.example.Invoicely.DTO.UserRequestDTO;
import com.example.Invoicely.DTO.UserResponseDTO;
import com.example.Invoicely.enums.Roles;
import com.example.Invoicely.exception.UnauthorizedException;
import com.example.Invoicely.model.User;
import com.example.Invoicely.repository.UserRepository;
import com.example.Invoicely.security.JwtUtil;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserResponseDTO register(UserRequestDTO userRequestDTO){
        //new users are always USER,nobody can make themselves ADMIN
        userRequestDTO.setRole(Roles.USER);
        return userService.createUser(userRequestDTO);
    }

    public AuthResponseDTO login(LoginRequestDTO loginRequestDTO){
        User user=userRepository.findByEmail(loginRequestDTO.getEmail())
                .orElseThrow(()-> new UnauthorizedException("Invalid email"));

        if(!passwordEncoder.matches(loginRequestDTO.getPassword(), user.getPassword())){
            throw new UnauthorizedException("Invalid email or password");
        }

        String token= jwtUtil.generateToken(user.getEmail());
        return new AuthResponseDTO(token, user.getEmail(),user.getRole());
    }
}
