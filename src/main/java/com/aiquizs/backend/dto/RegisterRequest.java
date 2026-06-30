package com.aiquizs.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterRequest {

    @NotBlank(message = "username required")
    private String username;

    @Size(min = 6, message = "password must be at least 6 chars")
    private String password;

    @Email(message = "invalid email")
    @NotBlank(message = "email required")
    private String email;
}
