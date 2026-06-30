package com.aiquizs.backend.controller;

import com.aiquizs.backend.dto.LoginRequest;
import com.aiquizs.backend.dto.RegisterRequest;
import com.aiquizs.backend.dto.TokenResponse;
import com.aiquizs.backend.entity.Role;
import com.aiquizs.backend.entity.Users;
import com.aiquizs.backend.repo.UsersRepo;
import com.aiquizs.backend.service.jwt.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final PasswordEncoder passwordEncoder;
    private final UsersRepo usersRepo;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;


    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest registerRequest){

        Users user = Users.builder()
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .useName(registerRequest.getUsername())
                .role(Role.USER)
                .premium(false)
                .build();

        usersRepo.save(user);

        return ResponseEntity.ok(
                TokenResponse.builder()
                        .token(jwtService.generateToken(user.getEmail()))
                        .build()
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest){
        System.out.println(SecurityContextHolder.getContext().getAuthentication().getName());
        System.out.println(SecurityContextHolder.getContext().getAuthentication());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword())
            );
        } catch (BadCredentialsException ex) {
            throw new RuntimeException("Invalid email or password");
        }

        return ResponseEntity.ok(TokenResponse.builder()
                .token(jwtService.generateToken(loginRequest.getEmail()))
                .build());
    }

}
