package com.example.Invoicely.security;

import com.example.Invoicely.model.User;
import com.example.Invoicely.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)throws ServletException, IOException{

        //1.read the Authorization header
        String header=request.getHeader("Authorization");

        //2.it should look like:Bearer <token>
        if(header != null && header.startsWith("Bearer ")){
            String token = header.substring(7);

            //3.check the token
            if(jwtUtil.isTokenValid(token)){
                String email= jwtUtil.getEmailFromToken(token);
                User user=userRepository.findByEmail(email).orElse(null);

                //4.tell spring this request is from this user
                if(user!=null){
                    SimpleGrantedAuthority role=new SimpleGrantedAuthority("ROLE_" + user.getRole().name());
                    UsernamePasswordAuthenticationToken authentication=
                            new UsernamePasswordAuthenticationToken(email,null, List.of(role));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        }

        //5.continue to the controller
        filterChain.doFilter(request,response);
    }
}
