package com.agriconnect.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthRequest {
    @NotBlank(message = "Login identifier (email or phone number) is required")
    private String loginIdentifier;
    
    @NotBlank(message = "Password is required")
    private String password;
}
