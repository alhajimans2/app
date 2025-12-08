package com.agriconnect.service;

import com.agriconnect.dto.AuthRequest;
import com.agriconnect.dto.AuthResponse;
import com.agriconnect.dto.RegisterRequest;
import com.agriconnect.dto.UserDTO;
import com.agriconnect.entity.User;
import com.agriconnect.exception.EntityNotFoundException;
import com.agriconnect.repository.UserRepository;
import com.agriconnect.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final ModelMapper modelMapper;

    public AuthResponse register(RegisterRequest registerRequest) {
        if (userRepository.findByPhoneNumber(registerRequest.getPhoneNumber()).isPresent()) {
            throw new IllegalArgumentException("Phone number already registered");
        }

        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        User user = User.builder()
                .firstName(registerRequest.getFirstName())
                .lastName(registerRequest.getLastName())
                .phoneNumber(registerRequest.getPhoneNumber())
                .email(registerRequest.getEmail())
                .password(passwordEncoder.encode(registerRequest.getPassword()))
                .userType(registerRequest.getUserType())
            .location(registerRequest.getLocation())
            .bio(registerRequest.getBio())
                .active(true)
                .verified(true)
                .build();

        userRepository.save(user);

        String jwt = jwtService.generateToken(user.getUsername());
        UserDTO userDTO = modelMapper.map(user, UserDTO.class);
        return AuthResponse.builder().token(jwt).user(userDTO).message("Registration successful").build();
    }

    public AuthResponse authenticate(AuthRequest authRequest) {
        // Find user by either email or phone number
        User user = userRepository.findByPhoneNumber(authRequest.getLoginIdentifier())
                .orElseGet(() -> userRepository.findByEmail(authRequest.getLoginIdentifier())
                        .orElseThrow(() -> new EntityNotFoundException("User not found with identifier: " + authRequest.getLoginIdentifier())));

        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getPhoneNumber(), authRequest.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            String jwt = jwtService.generateToken(user.getUsername());
            UserDTO userDTO = modelMapper.map(user, UserDTO.class);
            return AuthResponse.builder().token(jwt).user(userDTO).message("Login successful").build();
        } catch (BadCredentialsException e) {
            throw new IllegalArgumentException("Invalid credentials");
        }
    }

    public UserDTO getCurrentUser() {
        String identifier = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByPhoneNumber(identifier)
                .orElseGet(() -> userRepository.findByEmail(identifier)
                        .orElseThrow(() -> new EntityNotFoundException("User not found with identifier: " + identifier)));
        return modelMapper.map(user, UserDTO.class);
    }
}