package com.example.Invoicely.security;

import com.example.Invoicely.exception.UnauthorizedException;
import com.example.Invoicely.model.User;
import com.example.Invoicely.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final UserRepository userRepository;

    //returns the user who is logged in (taken from the token)
    public User get(){
        //JwtAuthFilter stored the email as the name
        String email= SecurityContextHolder.getContext().getAuthentication().getName();

        return userRepository.findByEmail(email)
                .orElseThrow(()-> new UnauthorizedException("User not found"));
    }
}
